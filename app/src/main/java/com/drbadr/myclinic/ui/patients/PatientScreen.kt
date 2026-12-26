package com.drbadr.myclinic.ui.patients

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.canSeeMoney
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.refuse
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ClinicCard
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.international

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
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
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
        Text("المريض مش موجود", Modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge)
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
    val money = remember(state.revision, patientId) { patientMoney(state.repo, patientId) }
    val rows = remember(state.revision, patientId) { statementRows(state.repo, patientId) }
    var dialog by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableStateOf("visits") }
    var editPay by remember { mutableStateOf<com.drbadr.myclinic.core.Payment?>(null) }
    var editDisc by remember { mutableStateOf<com.drbadr.myclinic.core.Discount?>(null) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        HeadRow(
            p = p,
            canMoney = canMoney,
            onBack = { state.open(Route.Patients) },
            onWhatsapp = {
                val intl = international(p.phone)
                if (intl == null) {
                    notice = "المريض ملوش رقم مسجّل"
                } else {
                    val i = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$intl"))
                        .setPackage("com.whatsapp.w4b")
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
        "delete" -> AlertDialog(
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
        AlertDialog(
            onDismissRequest = { state.refusal = null },
            title = { Text("محتاج حاجة كمان") },
            text = { Text(r.cause, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = { TextButton(onClick = { state.refusal = null }) { Text(r.fixLabel) } }
        )
    }
}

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
    val pal = LocalPalette.current
    // تلات صفوف مش صف واحد: ست حاجات في سطر واحد بتقص آخر واحدة، وكانت «مسح الملف بالكامل»
    // اللي بتتقص — أخطر زرار في الشاشة.
    Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹ المرضى", maxLines = 1, softWrap = false) }
            Text(
                "ملف المريض",
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            TextButton(onClick = onEditData) { Text("تعديل البيانات", maxLines = 1, softWrap = false) }
        }
        // فوق ~1.5× الاسم والأزرار بيتخانقوا على نفس السطر: الاسم الطويل بياخد 278px
        // بس ويتقص بالـ«…» (مقاس على 2.0: 757,343..1035)، والأزرار واخدة الباقي.
        // فوق الحد ده الأزرار بتنزل سطر لوحدها والاسم بياخد العرض كله سطرين — وعلى
        // 1.0 مفيش أي تغيير: نفس الصف، نفس maxLines، نفس المسافات بالحرف.
        val actions: @Composable () -> Unit = {
            TextButton(onClick = onWhatsapp) { Text("واتساب", maxLines = 1, softWrap = false) }
            if (canMoney) {
                TextButton(onClick = onEditMoney) { Text("تعديل الفلوس", maxLines = 1, softWrap = false) }
            }
        }
        if (LocalDensity.current.fontScale > 1.5f) {
            Text(
                p.name,
                Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { actions() }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    p.name,
                    Modifier.weight(1f).padding(horizontal = 6.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                actions()
            }
        }
        if (canDelete) {
            TextButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
                Text("مسح الملف بالكامل", color = pal.danger, maxLines = 1, softWrap = false)
            }
        }
    }
}
