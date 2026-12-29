package com.drbadr.myclinic.ui.patients

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.Wa
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.canSeeMoney
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.refuse
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ClinicCard
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.rememberKeptScroll

/**
 * ملف المريض — ترتيب التطبيق القديم (PatientActivity): صف الهيد، مربعات الفلوس التلاتة،
 * كارت الأزرار الستة، كشف الحساب، والتابات الخمسة. الملف ده مش بيملك الشل: التوب بار
 * والتاب بار من الشل، والفلوس كلها ورا صلاحية `accounts` زي الصفحة.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PatientFileScreen(state: AppState, patientId: String) {
    // «عرض المرضى وملفاتهم»: الملف نفسه مش الليستة بس. المساعد اللي مفتاحه مقفول
    // بيقدر يختار مريض عشان يحجزله (`patientsForLookup`)، ومايقدرش يقرا ملفه:
    // الاسم والتليفون والعنوان والزيارات والروشتات. الشاشة بتفتح وتقول السبب.
    if (!state.identity.can("patients")) {
        val refusal = refuse(
            Guards.PERMISSION,
            "الحساب ده مش مسموح له بملف المريض. الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
            "روح للرئيسية",
            state.diag
        )
        Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("patientscreen:1")).padding(16.dp)) {
            ClinicCard {
                Text("مش مسموح", style = MaterialTheme.typography.titleMedium)
                Text(refusal.cause, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodyLarge)
                TextButton(onClick = { state.open(Route.Home) }) { Text(refusal.fixLabel) }
            }
        }
        return
    }
    val p = state.repo.patient(patientId)
    if (p == null) {
        // السجل مش موجود — أو لسه ماجاش. الاتنين مش نفس الحالة: التطبيق بيرجع لملف
        // المريض اللي كان مفتوح قبل ما يتقفل، والقراءة بتخلص بعده، فقبل كده الشاشة
        // كانت بتقول «المريض مش موجود» على مريض موجود. الجملة دي بتتقال بعد قراءة
        // ناجحة بس؛ وقبلها الشاشة بتقول إنها بتجيب، ولو القراءة فشلت بتقول السبب.
        val waiting = !state.loadedOnce && !state.readFailed
        Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("patientscreen:2")).padding(16.dp)) {
            ClinicCard {
                Text(
                    if (waiting) "بنجيب ملف المريض…" else "المريض مش موجود",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    when {
                        waiting -> "البيانات لسه بتوصل من السحابة."
                        state.readFailed -> "مقدرتش أقرا المرضى من السحابة — جرّب تاني بعد شوية."
                        else -> "السجل ده مش موجود في العيادة دلوقتي. لو اتمسح وهو مقفول، مفيش حاجة تتعرض."
                    },
                    Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
                TextButton(onClick = { state.open(Route.Patients) }) { Text("قايمة المرضى") }
            }
        }
        return
    }
    val ready = state.identity as? IdentityState.Ready
    val canMoney = ready != null && ready.can("accounts")
    // أرصدة المريض: قراية. بتتعرض للي عنده «الحسابات» أو «شوف الأسعار والأرصدة».
    // الكتابة (دفعة/خصم/تعديل فلوس/زيارة بسعر) لسه على «الحسابات» بس.
    val canSeeMoney = ready != null && ready.canSeeMoney()
    val canDelete = ready != null && ready.can("delete")
    val refuseMoney = {
        state.refusal = refuse(
            Guards.PERMISSION,
            "الفلوس دي صلاحية المدير — الدكتور بيقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
            "تمام",
            state.diag
        )
        Unit
    }
    val ctx = LocalContext.current
    val money = remember(state.revision, patientId) {
        patientMoney(
            state.repo,
            patientId,
            // التعارض المستني قرار بيتشال من الإجمالي، والزيادة المدفوعة ليها سطرها.
            com.drbadr.myclinic.core.PaymentConflicts.pendingAmount(ctx)
        )
    }
    val rows = remember(state.revision, patientId) { statementRows(state.repo, patientId) }
    var dialog by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableStateOf("visits") }
    var editPay by remember { mutableStateOf<com.drbadr.myclinic.core.Payment?>(null) }
    var editDisc by remember { mutableStateOf<com.drbadr.myclinic.core.Discount?>(null) }

    // **تعارض دفعة**: نفس الفلوس مسجلة مرتين على نفس المريض. السؤال بيتعرض على ملف
    // المريض صاحبه — المكان اللي الرقم الغلط بيبان فيه — والحوار نفسه `ConflictScreenGuarded`
    // بيسأل عن صلاحية «الحسابات» قبل ما يرسم أي مبلغ.
    //
    // القرار بيكتب عبر `ConflictResolve` (اللي بيمرّ على نفس حارس التعارض في
    // `FirestoreRepo`)، وبعد ما ينجح السطر بيتشال من السجل المحلي. «بعدين» مش قرار:
    // بيسيب السجل زي ما هو والحوار مايفتحش تاني في نفس الجلسة.
    val actor = (state.identity as? IdentityState.Ready)
        ?.let { com.drbadr.myclinic.core.displayNameOf(it).ifBlank { "—" } } ?: "—"
    val pendingConflict = remember(state.revision) {
        com.drbadr.myclinic.core.PaymentConflicts.all(ctx).firstOrNull { it.patientId == patientId }
    }
    var conflictLater by remember { mutableStateOf<String?>(null) }
    if (pendingConflict != null && conflictLater != pendingConflict.conflictDocId) {
        val c = pendingConflict
        com.drbadr.myclinic.ui.ConflictScreenGuarded(
            state = state,
            conflict = c,
            onBothAreRight = {
                if (com.drbadr.myclinic.core.ConflictResolve.bothAreRight(state.repo, c, actor)) {
                    com.drbadr.myclinic.core.PaymentConflicts.remove(ctx, c.conflictDocId)
                }
                state.bumpRevision()
            },
            onKeepFirst = {
                if (com.drbadr.myclinic.core.ConflictResolve.keepFirst(state.repo, c, actor)) {
                    com.drbadr.myclinic.core.PaymentConflicts.remove(ctx, c.conflictDocId)
                }
                state.bumpRevision()
            },
            onKeepSecond = {
                if (com.drbadr.myclinic.core.ConflictResolve.keepSecond(state.repo, c, actor)) {
                    com.drbadr.myclinic.core.PaymentConflicts.remove(ctx, c.conflictDocId)
                }
                state.bumpRevision()
            },
            onLater = { conflictLater = c.conflictDocId }
        )
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("patientscreen:3"))) {
        HeadRow(
            p = p,
            canMoney = canMoney,
            // الرجوع بيرجع للشاشة اللي فتح منها الملف — الطابور أو البحث أو المرضى —
            // مش لـ«المرضى» على طول. قبل كده كان بيفقد الشاشة اللي جه منها.
            onBack = { state.back() },
            onWhatsapp = {
                // نفس دالة الروشتة بالظبط ([Wa.intent]): واتساب بزنس بس، والشات على
                // المريض مباشرة. قبل كده كان `https://wa.me` + `setPackage`، وده بيرمي
                // ActivityNotFoundException لو التطبيق مابيعرّفش فلتر VIEW على wa.me —
                // فالزرار كان يقول «مش متسطب» على تليفون متسطب عليه.
                val i = Wa.intent(p.phone, "")
                if (i == null) {
                    notice = "المريض ملوش رقم مسجّل"
                } else {
                    try {
                        ctx.startActivity(i)
                    } catch (e: ActivityNotFoundException) {
                        notice = "واتساب بيزنس مش متسطب على التليفون"
                    }
                }
            },
            canDelete = canDelete,
            onEditMoney = { dialog = "money" },
            onEditData = { dialog = "data" },
            onDelete = { if (canDelete) dialog = "delete" else notice = "مسح الملف محتاج صلاحية الحذف" }
        )

        if (canSeeMoney) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                PatientMoneyTiles(money)
                // **الزيادة المدفوعة ليها سطر** (قراره ٢٩/١٢): الرصيد كان بيمتصّها،
                // وصفر صامت هو اللي خلّى الدفعة المضاعفة تفضل مستخبية. الرقم بيتعرض
                // باسمه لحد ما يتفضّ، ومابيتخصمش من مديونية زيارة تانية.
                val credits = com.drbadr.myclinic.core.Money(state.repo).visitCreditLines(patientId)
                if (credits.isNotEmpty()) {
                    val total = credits.sumOf { it.excess }
                    Text(
                        "زيادة مدفوعة على زيارة: " + com.drbadr.myclinic.core.Fmt.money(total / 100.0),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = LocalPalette.current.warn,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    credits.forEach { c ->
                        Text(
                            com.drbadr.myclinic.core.Fmt.date(c.at) + " · اتدفع " +
                                com.drbadr.myclinic.core.Fmt.money(c.paid / 100.0) + " وصافيها " +
                                com.drbadr.myclinic.core.Fmt.money(c.net / 100.0),
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalPalette.current.muted
                        )
                    }
                }
            }
        }

        ClinicCard {
            // كل زرار بحجم كلامه وبيلف لسطر جديد لما مفيش مكان: مفيش وزن ثابت يقص كلمة
            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton({ if (canMoney) dialog = "visit" else refuseMoney() }) { Text("+ زيارة / خدمة", maxLines = 1, softWrap = false) }
                OutlinedButton({ if (canMoney) dialog = "pay" else refuseMoney() }) { Text("+ دفعة", maxLines = 1, softWrap = false) }
                OutlinedButton({ if (canMoney) dialog = "disc" else refuseMoney() }) { Text("+ خصم", maxLines = 1, softWrap = false) }
                OutlinedButton({ if (canMoney) dialog = "money" else refuseMoney() }) { Text("تعديل الفلوس", maxLines = 1, softWrap = false) }
                OutlinedButton({ dialog = "fu" }) { Text("+ متابعة", maxLines = 1, softWrap = false) }
                OutlinedButton({ state.open(Route.PrescriptionsFor(p.id)) }) {
                    Text("+ روشتة", maxLines = 1, softWrap = false)
                }
            }
            if (p.address.isNotBlank()) {
                Text("📍 " + p.address, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodyMedium)
            }
            if (p.note.isNotBlank()) {
                Text("📝 " + p.note, Modifier.padding(top = 2.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }

        if (canMoney) {
            PatientStatementCard(rows = rows, balance = money.balance)
        }

        PatientTabs(
            state = state, patient = p, tab = tab, onTab = { tab = it },
            onEditPayment = { pay -> editPay = pay },
            onEditDiscount = { d -> editDisc = d }
        )
        notice?.let {
            Text(it, Modifier.padding(horizontal = 18.dp, vertical = 6.dp), style = MaterialTheme.typography.bodyMedium)
        }

        editDisc?.let { d ->
            EditDiscountDialog(
                state.repo, d,
                onDone = { notice = it; state.bumpRevision() },
                onClose = { editDisc = null },
                allowed = canMoney
            )
        }

        // تعديل دفعة: الحوار بياخد الدفعة اللي اتضغط عليها، مش بيدوّر عليها تاني.
        editPay?.let { pay ->
            EditPaymentDialog(
                state.repo, pay,
                onDone = { notice = it; state.bumpRevision() },
                onClose = { editPay = null },
                allowed = canMoney
            )
        }
    }

    // كل حوار بيرجع برسالة، ولازم يقول للملف يقرا تاني. القوايم في الملف محفوظة بـ
    // `remember(state.revision)`، فمن غير الزيادة دي الزيارة أو الدفعة بتتكتب في المستودع
    // والشاشة بتفضل عرضة القايمة القديمة — اللي بيسجّل بيشوف «مفيش» ويفتكر إنه ضاع.
    when (dialog) {
        "visit" -> AddVisitDialog(state.repo, p, onDone = { notice = it; state.bumpRevision() }, onClose = { dialog = null }, allowed = canMoney)
        "pay" -> AddPaymentDialog(
            state.repo, p, (ready?.email ?: "").ifBlank { "—" },
            onDone = { notice = it; state.bumpRevision() }, onClose = { dialog = null },
            allowed = canMoney
        )
        "disc" -> AddDiscountDialog(state.repo, p, onDone = { notice = it; state.bumpRevision() }, onClose = { dialog = null }, allowed = canMoney)
        "fu" -> AddFollowUpDialog(state.repo, p, onDone = { notice = it; state.bumpRevision() }, onClose = { dialog = null })
        "money" -> EditMoneyDialog(state.repo, p, onDone = { notice = it; state.bumpRevision() }, onClose = { dialog = null }, allowed = canMoney)
        "data" -> EditPatientDialog(state.repo, p, onDone = { notice = it; state.bumpRevision() }, onClose = { dialog = null })
        "delete" -> GlassAlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("مسح الملف بالكامل؟") },
            text = { Text("ملف ${p.name} وكل زياراته ومدفوعاته هيتشالوا. مش هينفع يرجعوا.") },
            confirmButton = {
                TextButton(onClick = {
                    state.repo.deletePatient(p.id)
                    dialog = null
                    state.open(Route.Patients)
                }) { Text("امسح") }
            },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text("إلغاء") } }
        )
    }

    // رفض الفعل: بيظهر جوه الملف نفسه، بسبب وزرار — مش زرار بيختفي في صمت.
    state.refusal?.let { r ->
        GlassAlertDialog(
            onDismissRequest = { state.refusal = null },
            title = { Text("محتاج حاجة كمان") },
            text = { Text(r.cause, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = { TextButton(onClick = { state.refusal = null }) { Text(r.fixLabel) } }
        )
    }
}

// الـopt-in مش بيورث من الشاشة لدالة تانية، والوحدة دي مالهاش -opt-in عام:
// `FlowRow` هنا محتاج تصريحه بنفسه وإلا بيبقى خطأ بناء مش تحذير.
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeadRow(
    p: Patient,
    canMoney: Boolean,
    canDelete: Boolean,
    onBack: () -> Unit,
    onWhatsapp: () -> Unit,
    onEditMoney: () -> Unit,
    onEditData: () -> Unit,
    onDelete: () -> Unit
) {
    val ctx = LocalContext.current
    val pal = LocalPalette.current
    // تلات صفوف مش صف واحد: ست حاجات في سطر واحد بتقص آخر واحدة، وكانت «مسح الملف بالكامل»
    // اللي بتتقص — أخطر زرار في الشاشة.
    Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp)) {
        // **العنوان بينزل سطر لوحده على 1.5 وفوق.**
        // المقيس على جهاز (خط 2.0، إطار 1080px): «‹ المرضى» 241px + «ملف المريض» 270px
        // + «تعديل البيانات» 381px = 892px (الإطار ده كان فيه «‹ المرضى»؛ «‹ رجوع»
        // أضيق، فده أسوأ حالة). على شاشة 393dp (1080px) بيدخل بالعافية،
        // وعلى 384dp (768px، api34-small) المتاح 728px بس — العنوان اللي واخد
        // `weight(1f)` بيفضل له ~100px فبيتقص (maxLines = 1، مفيش لف).
        // الحل: على 1.5 وفوق الزرارين في سطر والعنوان سطر كامل تحته. على 1.0 و1.3
        // السطر زي ما هو بالحرف.
        val titleOnOwnLine = androidx.compose.ui.platform.LocalDensity.current.fontScale >= 1.5f
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹ رجوع", maxLines = 1, softWrap = false) }
            if (titleOnOwnLine) {
                Spacer(Modifier.weight(1f))
            } else {
                Text(
                    "ملف المريض",
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
            TextButton(onClick = onEditData) { Text("تعديل البيانات", maxLines = 1, softWrap = false) }
        }
        if (titleOnOwnLine) {
            Text(
                "ملف المريض",
                Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        // الاسم بياخد سطر كامل بعرض الشاشة وبيلفّ على قد ما يحتاج: الصف بيكبر،
        // والاسم مابيتقصّش. قبل كده كان بيلفّ مع الأزرار في سطر واحد ويتقصّ بالـ«…»
        // («أحمد محمود عبد الرحمن السيد إبر…») — وده عيب حقيقي في ملف المريض على
        // المقاس العادي، مش على 2.0 بس. الحاوية اللي بتقصّ نص مالهاش عرض ثابت هنا،
        // فالحل إن السطر يطول، مش إن الخط يصغر ولا الاسم يتقصّ.
        val actions: @Composable () -> Unit = {
            TextButton(onClick = onWhatsapp) { Text("واتساب", maxLines = 1, softWrap = false) }
            if (canMoney) {
                TextButton(onClick = onEditMoney) { Text("تعديل الفلوس", maxLines = 1, softWrap = false) }
            }
        }
        // والخط أكبر: ده السطر اللي الدكتور بيقراه في الملف، وهو طالب خط أكبر.
        // **مفيش `maxLines` ومفيش `…`**: أي سقف بيرجّع نفس العيب عند اسم أطول —
        // السقف بيخلّي «الاسم يجيب ولا لأ» سؤال عن طول النص بدل ما يكون سؤال عن العرض.
        Text(
            p.name,
            Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        // التليفون تحت الاسم زي ما طلب. نفس الحقل اللي قايمة المرضى بتعرضه
        // (`Screens.kt:719`) من غير تنسيق زيادة، عشان الرقم يبقى واحد في كل شاشة.
        if (p.phone.isNotBlank()) {
            Text(
                p.phone,
                Modifier.fillMaxWidth().padding(horizontal = 6.dp).clickable {
                    if (p.phone.isNotBlank()) {
                        val clipboard = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        if (clipboard != null) {
                            clipboard.setPrimaryClip(ClipData.newPlainText("رقم المريض", p.phone))
                            Toast.makeText(ctx, "اتنسخ", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = pal.muted
            )
        }
        // والأزرار في FlowRow: بيلفّوا سطر لوحدهم عند الخط الكبير بدل ما يزنقوا الاسم.
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) { actions() }
        if (canDelete) {
            TextButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
                Text("مسح الملف بالكامل", color = pal.danger, maxLines = 1, softWrap = false)
            }
        }
    }
}
