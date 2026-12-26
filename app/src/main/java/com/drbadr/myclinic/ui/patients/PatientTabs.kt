package com.drbadr.myclinic.ui.patients

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Discount
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.canSeeMoney
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ClinicCard
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.TS

/**
 * تابات ملف المريض الخمسة بترتيب القديم: الزيارات · المدفوعات · الخصومات · المتابعات ·
 * الروشتات، وكل تاب عليه عدده. الجداول بسيطة: سطر لكل حركة.
 */
@Composable
fun PatientTabs(
    state: AppState,
    patient: Patient,
    tab: String,
    onTab: (String) -> Unit,
    onEditPayment: (Payment) -> Unit = {},
    onEditDiscount: (Discount) -> Unit = {}
) {
    val repo = state.repo
    val visits = remember(state.revision, patient.id) { repo.visitsOf(patient.id).sortedByDescending { it.at } }
    val pays = remember(state.revision, patient.id) { repo.paymentsOf(patient.id).sortedByDescending { it.at } }
    val discs = remember(state.revision, patient.id) { repo.discountsOf(patient.id) }
    val fus = remember(state.revision, patient.id) { repo.followUps().filter { it.patientId == patient.id } }
    val rxs = remember(state.revision, patient.id) { repo.prescriptions().filter { it.patientId == patient.id } }
    val pal = LocalPalette.current
    val money = remember(state.repo) { Money(state.repo) }
    // فلوس التابات: المدفوعات والخصومات دفاتر فلوس («الحسابات»)، وأسعار الزيارات
    // قراية (الحسابات أو «شوف الأسعار والأرصدة»). غير كده مفيش رقم فلوس في التاب.
    val canMoney = state.identity.can("accounts")
    val canSeeMoney = state.identity.canSeeMoney()
    val canDelete = state.identity.can("delete")
    // التعديل مايتعرضش قبل ما المستودع يحمّل: حوار على قايمة فاضية معناه تعديل على
    // دفعة مش موجودة. النسخة التجريبية محمّلة بطبيعتها.
    val canEditPay = canMoney && (repo !is FirestoreRepo || repo.isLoaded())
    // الزيارة اللي الدكتور طلب يمسحها — الحوار بيتفتح باسم المريض وتاريخ الزيارة والمبلغ
    // المدفوع، عشان مسح زيارة فلوس مش ضغطة صامتة
    var askDeleteVisit by remember { mutableStateOf<Visit?>(null) }
    // رسالة بعد المسح: الصفحة بتقول «الزيارة اتمسحت» أو «الزيارة وN دفعة اتمسحوا»،
    // والتطبيق كان بيقفل الحوار ويرسم من غير ما يقول حاجة
    var notice by remember { mutableStateOf<String?>(null) }

    ClinicCard {
        // شرايط التابات بعرض كلامها وبتتزحلق أفقيًا: الوزن الثابت كان بيقص
        // «المدفوعات» و«الخصومات» من أول حرف.
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TabChip("visits", "الزيارات", visits.size, tab, onTab)
            TabChip("payments", "المدفوعات", pays.size, tab, onTab)
            TabChip("discounts", "الخصومات", discs.size, tab, onTab)
            TabChip("followups", "المتابعات", fus.size, tab, onTab)
            TabChip("rx", "الروشتات", rxs.size, tab, onTab)
        }

        when (tab) {
            // الزيارة زي جدول الزيارات في الصفحة (app.js:2251): بنودها بسعر كل واحد
            // (`recItemsHTML`)، وبعدها سطر الخصم لو فيه، والسعر في الآخر — مش رقم واحد
            // مكان اللي اتعمل.
            // «اتدفع» و«الباقي» زي عمودين الصفحة (`app.js:2250-2252`): الدفعة اللي مربوطة
            // بالزيارة دي بس (`visitPaid`)، والباقي = الصافي ناقصها. الدفعة اللي على الحساب
            // من غير زيارة مش بتتحسب هنا — ده اللي بتعمله الصفحة بالحرف.
            "visits" -> { visits.forEach { v ->
                val paid = if (canSeeMoney) {
                    pays.filter { it.visitId == v.id }.sumOf { it.amount }
                } else 0.0
                VisitRow(
                    v, canSeeMoney, paid,
                    onDelete = if (canDelete) ({
                        // مش بنعرض المسح على صورة ناقصة: لو الدفعات ماحمّلتش، «مفيش
                        // دفعات» مش حقيقة، والمسح على كده بيسيب دفعات يتيمة في السحابة
                        if (repo.isLoaded()) askDeleteVisit = v
                        else notice = "البيانات لسه ماحمّلتش — جرّب تاني قبل ما تمسح"
                    }) else null
                )
            }
            // الزيارات بتحسب الباقي من الدفعات المربوطة بيها بس (cf1035d)، فمجموع
                // «فاضل» فيها مايساويش رصيد الحساب لما فيه دفعات على الحساب. السطر ده
                // بيقفل الفرق على نفس الشاشة اللي الدكتور بيقرا منها المطلوب.
                if (canSeeMoney) {
                    val acct = money.accountPaid(patient.id)
                    val acctDisc = money.discountTotal(patient.id)
                    val credit = money.visitCredit(patient.id)
                    if (acct != 0L || acctDisc != 0L || credit != 0L) Text(
                        "على الحساب: دفعات " + money.text(acct) +
                            " · خصم " + money.text(acctDisc) +
                            (if (credit != 0L) " · زيادة مدفوعة " + money.text(credit) else "") +
                            " · رصيد الحساب: " + money.owed(money.balance(patient.id)),
                        Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = pal.muted
                    )
                }
            }
            "payments" -> if (!canMoney) {
                Text(
                    "المدفوعات محتاجة صلاحية الحسابات — الدكتور بيقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
                    Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = pal.muted
                )
            } else pays.forEach { p ->
                Line(
                    left = Fmt.date(p.at),
                    mid = "دفعة · " + p.method.label,
                    right = Fmt.money(p.amount),
                    action = if (canEditPay) "تعديل" else null,
                    onAction = { onEditPayment(p) }
                )
            }
            "discounts" -> if (!canMoney) {
                Text(
                    "الخصومات محتاجة صلاحية الحسابات — الدكتور بيقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
                    Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = pal.muted
                )
            } else {
                var askDelete by remember { mutableStateOf<String?>(null) }
                discs.forEach { d ->
                    Line(
                        left = d.date,
                        mid = if (d.note.isBlank()) "خصم" else "خصم · " + d.note,
                        right = Fmt.money(d.amount),
                        action = if (canDelete) "مسح" else null,
                        onAction = { askDelete = d.id },
                        action2 = if (canEditPay) "تعديل" else null,
                        onAction2 = { onEditDiscount(d) }
                    )
                }
                askDelete?.let { id ->
                    androidx.compose.material3.AlertDialog(
                        onDismissRequest = { askDelete = null },
                        title = { Text("تحذف الخصم؟") },
                        text = { Text("الخصم هيتشال من كشف الحساب والرصيد هيرجع زي ما كان.") },
                        confirmButton = {
                            TextButton(onClick = {
                                repo.deleteDiscount(id)
                                askDelete = null
                            }) { Text("مسح") }
                        },
                        dismissButton = { TextButton(onClick = { askDelete = null }) { Text("إلغاء") } }
                    )
                }
            }
            "followups" -> fus.forEach { f ->
                Line(
                    left = Fmt.date(f.due),
                    mid = when {
                        f.cancelled -> "ملغية"
                        f.done -> "خلصت"
                        f.everyDays > 0 -> Ar.every(f.everyDays)
                        else -> "متابعة"
                    },
                    right = f.note
                )
            }
            "rx" -> rxs.forEach { r ->
                Line(left = Fmt.date(r.at), mid = "${r.lines.size} دواء", right = "")
            }
        }
        if (empty(tab, visits.size, pays.size, discs.size, fus.size, rxs.size)) {
            Text(
                "مفيش حاجة في التاب ده لسه",
                Modifier.padding(top = 8.dp),
                style = androidx.compose.ui.text.TextStyle(fontSize = TS.meta),
                color = pal.muted
            )
        }

        // حوار مسح الزيارة — نفس كلام الصفحة القديمة بالحرف (`deleteVisitModal`،
        // app.js:3638-3658): اسم المريض والتاريخ والسعر، وعدد الدفعات المربوطة وإجماليها،
        // والخيارين اللي الصفحة بتديهم: تمسحهم معاها، أو تسيبهم في الحساب.
        askDeleteVisit?.let { v ->
            val linked = pays.filter { it.visitId == v.id }
            val paidTotal = linked.sumOf { it.amount }
            // المبلغ اللي بيتشال من الحساب هو اللي الحساب نفسه بيحسبه (`visitNet`)، مش
            // `priceOverride ?: total` — الاتنين بيختلفوا لما الخصم أكبر من البنود،
            // والحوار كان بيوعد برقم غير اللي بيتشال فعلًا
            val money = Money(repo)
            val shownNet = money.text(money.visitNet(v))
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { askDeleteVisit = null },
                title = { Text("حذف الزيارة") },
                text = {
                    Column {
                        Text(
                            patient.name + " — " + Fmt.date(v.at) + " · " + shownNet,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (linked.isNotEmpty()) {
                            Text(
                                "فيه " + linked.size + " دفعة متسجلة على الزيارة دي بإجمالي " + Fmt.money(paidTotal) + ".",
                                Modifier.padding(top = 6.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = pal.muted
                            )
                            Text(
                                "لو مسحت الزيارة وسِبتهم: الفلوس هتفضل على حساب المريض — لو الزيارة " +
                                    "كانت متسدة يبقى له رصيد، ولو فيه زيارة تانية عليها فلوس هتتحسب " +
                                    "عليها هي، لأن الدفعة مش هتبقى مربوطة بحاجة.",
                                Modifier.padding(top = 4.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = pal.muted
                            )
                            OutlinedButton(
                                onClick = {
                                    repo.deleteVisit(v.id, true)
                                    askDeleteVisit = null
                                    notice = "الزيارة و" + linked.size + " دفعة اتمسحوا"
                                    state.bumpRevision()
                                },
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                colors = androidx.compose.material3.ButtonDefaults
                                    .outlinedButtonColors(contentColor = pal.danger)
                            ) { Text("امسح الزيارة والدفعات", maxLines = 1, softWrap = false) }
                            OutlinedButton(
                                onClick = {
                                    repo.deleteVisit(v.id, false)
                                    askDeleteVisit = null
                                    notice = "الزيارة اتمسحت والدفعات فضلت في الحساب"
                                    state.bumpRevision()
                                },
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                            ) { Text("امسح الزيارة واسيب الدفعات", maxLines = 1, softWrap = false) }
                        } else {
                            Text(
                                "مفيش دفعات مربوطة بالزيارة دي.",
                                Modifier.padding(top = 6.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = pal.muted
                            )
                            OutlinedButton(
                                onClick = {
                                    repo.deleteVisit(v.id, false)
                                    askDeleteVisit = null
                                    notice = "الزيارة اتمسحت"
                                    state.bumpRevision()
                                },
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                colors = androidx.compose.material3.ButtonDefaults
                                    .outlinedButtonColors(contentColor = pal.danger)
                            ) { Text("امسح الزيارة", maxLines = 1, softWrap = false) }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { askDeleteVisit = null }) { Text("رجوع") }
                }
            )
        }
        notice?.let {
            Text(
                it,
                Modifier.padding(top = 6.dp),
                style = androidx.compose.ui.text.TextStyle(fontSize = TS.meta),
                color = pal.muted
            )
        }
    }
}

private fun empty(tab: String, v: Int, p: Int, d: Int, f: Int, r: Int): Boolean = when (tab) {
    "visits" -> v == 0
    "payments" -> p == 0
    "discounts" -> d == 0
    "followups" -> f == 0
    else -> r == 0
}

@Composable
private fun TabChip(
    id: String,
    label: String,
    count: Int,
    current: String,
    onTab: (String) -> Unit
) {
    if (current == id) {
        androidx.compose.material3.Button(onClick = { onTab(id) }) {
            Text("$label ($count)", maxLines = 1, softWrap = false)
        }
    } else {
        OutlinedButton(onClick = { onTab(id) }) {
            Text("$label ($count)", maxLines = 1, softWrap = false)
        }
    }
}

@Composable
private fun Line(
    left: String,
    mid: String,
    right: String,
    action: String? = null,
    onAction: (() -> Unit)? = null,
    action2: String? = null,
    onAction2: (() -> Unit)? = null
) {
    val pal = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(left, style = androidx.compose.ui.text.TextStyle(fontSize = TS.meta), color = pal.muted)
        Text(mid, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, maxLines = 2)
        if (right.isNotBlank()) Text(right, style = MaterialTheme.typography.bodyMedium)
        if (action != null && onAction != null) TextButton(onClick = onAction) { Text(action) }
        if (action2 != null && onAction2 != null) TextButton(onClick = onAction2) { Text(action2) }
    }
}

/**
 * سطر زيارة في تاب «الزيارات»: التاريخ، وتحته كل خدمة على سطرها بسعرها، وبعدها
 * سطر الخصم «خصم − X» لو الزيارة عليها خصم، والسعر الصافي على الشمال — نفس ترتيب
 * `recItemsHTML` (البنود ثم الخصم) ونفس عمود السعر اللي بيحط «الخدمات X» تحت الصافي.
 */
@Composable
private fun VisitRow(
    v: Visit,
    showPrices: Boolean = true,
    paid: Double = 0.0,
    onDelete: (() -> Unit)? = null
) {
    val pal = LocalPalette.current
    val items = visitItems(v)
    val disc = visitDiscount(v)
    val net = v.priceOverride ?: v.total
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Text(
                Fmt.date(v.at),
                Modifier.weight(1f),
                style = androidx.compose.ui.text.TextStyle(fontSize = TS.meta),
                color = pal.muted
            )
            if (showPrices) Column(horizontalAlignment = Alignment.End) {
                Text(
                    Fmt.money(net),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                // الصفحة بتحط مجموع البنود تحت الصافي لما يكون فيه خصم
                if (disc > 0.0) {
                    Text(
                        "الخدمات " + Fmt.money(visitGross(v)),
                        style = androidx.compose.ui.text.TextStyle(fontSize = TS.meta),
                        color = pal.muted
                    )
                }
            }
        }
        // كل بند على سطره: الاسم من اليمين، وسعره على الشمال
        items.forEach { (name, price) ->
            Row(
                Modifier.fillMaxWidth().padding(top = 3.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                if (showPrices && price != 0.0) {
                    Text(
                        Fmt.money(price),
                        style = MaterialTheme.typography.bodyMedium,
                        color = pal.muted,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
        // وسطر الخصم آخر حاجة، بلون الأكسنت زي `.svc-disc` في الصفحة
        if (showPrices && disc > 0.0) {
            Text(
                "خصم − " + Fmt.money(disc),
                Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = pal.accent
            )
        }
        // وأخيرًا السطر اللي الصفحة بتقوله في عمودين («اتدفع» و«الباقي»): الرقم اللي
        // اتدفع على الزيارة دي، واللي لسه عليها. من غيرهم الطبيب يشوف الزيارة كلفت كام
        // ومايشوفش فاضل عليها كام — وده نص شغله.
        if (showPrices) {
            val rest = net - paid
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    "اتدفع " + (if (paid > 0.0) Fmt.money(paid) else "—"),
                    Modifier.weight(1f),
                    style = androidx.compose.ui.text.TextStyle(fontSize = TS.meta),
                    color = pal.muted
                )
                Text(
                    when {
                        rest > 0.004 -> "الباقي " + Fmt.money(rest)
                        net > 0.004 -> "مسدد"
                        disc > 0.0 -> "بالخصم"
                        else -> "مدفعش"
                    },
                    style = androidx.compose.ui.text.TextStyle(fontSize = TS.meta),
                    color = if (rest > 0.004) pal.warn else pal.muted
                )
            }
        }
        // ملاحظات الزيارة — عمود «ملاحظات» في جدول الصفحة
        if (v.notes.isNotBlank()) {
            Text(
                v.notes,
                Modifier.padding(top = 3.dp),
                style = androidx.compose.ui.text.TextStyle(fontSize = TS.meta),
                color = pal.muted
            )
        }
        // ومسح الزيارة: في الصفحة زر سلّة في آخر كل صف (`app.js:2255`)، ولازم يفضل
        // موجود — الزيارة اللي اتسجلت غلط مالهاش طريقة تتشال من غير كده
        if (onDelete != null) {
            TextButton(onClick = onDelete) {
                Text("مسح الزيارة", style = androidx.compose.ui.text.TextStyle(fontSize = TS.meta), color = pal.danger)
            }
        }
    }
}
