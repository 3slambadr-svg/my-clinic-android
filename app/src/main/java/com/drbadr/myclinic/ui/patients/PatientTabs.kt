package com.drbadr.myclinic.ui.patients

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.drbadr.myclinic.ui.FrostedPanel
import com.drbadr.myclinic.ui.screenEdgeInset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Discount
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.canSeeMoney
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ClinicCard
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.PrescriptionView
import com.drbadr.myclinic.ui.RxPdf
import com.drbadr.myclinic.ui.TS
import kotlinx.coroutines.launch
import com.drbadr.myclinic.ui.rememberKeptScroll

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
    // الروشتات بتتقرا من السحابة زي باقي الحاجات: قايمة فاضية قبل ما القراية تخلص
    // معناها «لسه ماجتش»، مش «مفيش روشتات» — وملف المريض مش مكان نقول فيه كلام غلط.
    val rxsLoaded = repo !is FirestoreRepo || repo.isLoaded()
    val pal = LocalPalette.current
    // فلوس التابات: المدفوعات والخصومات دفاتر فلوس («الحسابات»)، وأسعار الزيارات
    // قراية (الحسابات أو «شوف الأسعار والأرصدة»). غير كده مفيش رقم فلوس في التاب.
    val canMoney = state.identity.can("accounts")
    val canSeeMoney = state.identity.canSeeMoney()
    val canDelete = state.identity.can("delete")
    // التعديل مايتعرضش قبل ما المستودع يحمّل: حوار على قايمة فاضية معناه تعديل على
    // دفعة مش موجودة. النسخة التجريبية محمّلة بطبيعتها.
    val canEditPay = canMoney && (repo !is FirestoreRepo || repo.isLoaded())

    // **خصم الزيارة خصم.** عدّاد «الخصومات» كان بيعدّ سجلات الخصم المستقلة بس، فزيارة
    // «الخدمات 650 بعد خصم 50» كانت بتتحسب صفر — الدكتور شاف «الخصومات (0)» والخصم
    // مطبّق على السطر تحته (٢٩/١٢). الخصم اللي جوه الزيارة بيتعدّ هنا زي اللي على
    // الحساب، والتاب بيعرضه بسطر زي ما بيعرض التاني.
    val visitDiscs = visits.filter { com.drbadr.myclinic.core.Money.discountOf(it) > 0 }

    ClinicCard {
        // شرايط التابات بعرض كلامها وبتتزحلق أفقيًا: الوزن الثابت كان بيقص
        // «المدفوعات» و«الخصومات» من أول حرف.
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberKeptScroll("patienttabs:1")),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // العدّاد على تاب مقفول بيقول «—» مش «0»: الصفر معناه «مفيش»، والشرطة
            // معناها «مش من حقك». الفرق ده هو اللي بيمنع المساعد يقول لمريض إنه
            // ماعندوش تاريخ وهو عنده خمس زيارات.
            // عدّاد الزيارات مش رقم فلوس: التاب بيتقرا دلوقتي لكل الحسابات (الأسماء
            // والتواريخ)، فالعدّاد بيعدّ معاه بدل ما يقول «—» على تاب مفتوح.
            TabChip("visits", "الزيارات", visits.size.toString(), tab, onTab)
            // العدّاد بيسيب الملغاة بره (طلب ٢٩/١٢): تاب بيقول «٣ دفعات» ومجموعهم
            // دفعتين كان بيخلي الدكتور يدوّر على الدفعة التالتة في المجاميع.
            TabChip("payments", "المدفوعات", if (canMoney) pays.count { !it.isVoided }.toString() else "—", tab, onTab)
            TabChip("discounts", "الخصومات",
                if (canMoney) (discs.size + visitDiscs.size).toString() else "—", tab, onTab)
            TabChip("followups", "المتابعات", fus.size.toString(), tab, onTab)
            TabChip("rx", "الروشتات", rxs.size.toString(), tab, onTab)
        }

        when (tab) {
            // الزيارة زي جدول الزيارات في الصفحة (app.js:2251): بنودها بسعر كل واحد
            // (`recItemsHTML`)، وبعدها سطر الخصم لو فيه، والسعر في الآخر — مش رقم واحد
            // مكان اللي اتعمل.
            "visits" -> {
                // **الخدمة والتاريخ مش فلوس، والسعر فلوس.** الشاشة كانت بتقفل التاب كله
                // لحساب من غير صلاحية فلوس، فاللي عنده «المرضى» بس كان بيشوف «مش متاحة»
                // ومش عارف المريض اتعمل له إيه — والخدمة نفسها مش سر، سعرها هو السر.
                // `VisitRow(v, showPrices = canSeeMoney)` بيرسم الاسم والتاريخ دايمًا،
                // وبيشيل السعر والخصم و«زايد X» و«الخدمات X» لما الصلاحية مقفولة.
                // **الزيادة الحقيقية بس** — نفس قاعدة الكشف (`visitCreditLines`): زيارة
                // صافيها صفر وعليها دفعة مش «زايد»، لأن الحساب لسه عليه فلوس. القايمة
                // بتتحسب مرة واحدة للتاب، مش مرة لكل صف.
                val creditVisits = if (canSeeMoney) {
                    com.drbadr.myclinic.core.Money(state.repo).visitCreditLines(patient.id)
                        .map { it.visitId }.toSet()
                } else emptySet()
                visits.forEach { v -> VisitRow(v, canSeeMoney, state.repo, creditVisits) }
                // **مفيش سطر «زيادة مدفوعة»** (قراره ٢٩/١٢ 18:36). الأرقام زي ما هي،
                // والسطر اللي كان بيسمّي الزيادة اتشال من هنا ومن ملف المريض.
            }
            "payments" -> if (!canMoney) {
                Text(
                    "المدفوعات محتاجة صلاحية الحسابات — الدكتور بيقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
                    Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = pal.muted
                )
            } else pays.forEach { p ->
                // **الملغاة سطر ظاهر ومعلّم**، مش سطر بيتشال: الدفعة اتسجلت فعلًا،
                // والمبلغ مش داخل في الرصيد — السطر بيقول كده بدل ما يختفي.
                Line(
                    left = Fmt.date(p.at),
                    mid = "دفعة · " + p.method.label + if (p.isVoided) " · ملغاة" else "",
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
                // خصومات الزيارات الأول: دي اللي كانت بتتعدّ صفر والخصم على الشاشة.
                visitDiscs.forEach { v ->
                    Line(
                        left = Fmt.date(v.at),
                        mid = "خصم على زيارة",
                        right = Fmt.money(com.drbadr.myclinic.core.Money.discountOf(v) / 100.0)
                    )
                }
                discs.forEach { d ->
                    Line(
                        left = com.drbadr.myclinic.core.discountDateText(d),
                        mid = if (d.note.isBlank()) "خصم" else "خصم · " + d.note,
                        right = Fmt.money(d.amount),
                        action = if (canDelete) "مسح" else null,
                        onAction = { askDelete = d.id },
                        action2 = if (canEditPay) "تعديل" else null,
                        onAction2 = { onEditDiscount(d) }
                    )
                }
                askDelete?.let { id ->
                    GlassAlertDialog(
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
            "rx" -> {
                val ctx = androidx.compose.ui.platform.LocalContext.current
                val scope = androidx.compose.runtime.rememberCoroutineScope()
                var viewing by remember { mutableStateOf<Prescription?>(null) }
                var rxNotice by remember { mutableStateOf<String?>(null) }
                if (!rxsLoaded) {
                    Text(
                        "الروشتات بتتحمّل…",
                        Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = pal.muted
                    )
                } else rxs.forEach { r ->
                    // الصفحة بتدي كل صف «طباعة» و«فتح» (app.js:2222). قبل كده السطر
                    // كان نص ميت: الدكتور يشوف روشتة في ملف المريض ومش قادر يفتحها
                    // ولا يطبعها، ولازم يرجع للروشتات ويدور على المريض تاني.
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            Fmt.date(r.at),
                            style = androidx.compose.ui.text.TextStyle(fontSize = TS.meta),
                            color = pal.muted
                        )
                        Text(
                            "${r.lines.count { it.drugEn.isNotBlank() }} دواء",
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        TextButton(onClick = { viewing = r }) { Text("فتح") }
                        TextButton(onClick = {
                            // نفس الورق اللي من تاب الروشتات بالظبط: السن من ملف المريض
                            // اللي إحنا واقفين عليه، والملاحظات من السجل.
                            RxPdf.printRx(
                                ctx = ctx,
                                rx = r,
                                age = patient.age,
                                notes = r.notes,
                                onResult = { ok, why ->
                                    scope.launch { if (!ok) rxNotice = "الطباعة ماحصلتش: " + (why ?: "سبب غير معروف") }
                                }
                            )
                        }) { Text("طباعة") }
                    }
                }
                rxNotice?.let {
                    Text(it, Modifier.padding(top = 6.dp), style = MaterialTheme.typography.bodyMedium, color = pal.muted)
                }
                // «فتح» بيعرض الورقة فوق الشاشة زي ما هي (نفس شاشة الروشتة وأزرارها:
                // واتساب · نسخ · إغلاق). في دايلوج مش جوه التاب: التاب جوّه كولوم بيتسكرول،
                // وشاشة بتملا الشاشة جوّه سكرول بتتكسر.
                viewing?.let { rx ->
                    androidx.compose.ui.window.Dialog(
                        onDismissRequest = { viewing = null },
                        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
                    ) {
                        // شاشة الروشتة الكاملة زجاج حقيقي: `Surface` شفاف و`FrostedPanel`
                        // جواه (لقطة مضبّبة من اللي ورا الشيت تحت التلوين)، والورقة
                        // وأزرارها زي ما هي.
                        androidx.compose.material3.Surface(
                            // الروشتة كاملة الشاشة: من غير الحافة، أزرارها تحت شريط
                            // التنقل على أندرويد ١٥.
                            Modifier.fillMaxSize().imePadding().screenEdgeInset(),
                            color = androidx.compose.ui.graphics.Color.Transparent
                        ) {
                            // **الزجاج طبقة ورا المحتوى، مش صندوق حواليه.** الشيت لما بقى
                            // `FrostedPanel(Modifier.fillMaxSize()) { PrescriptionView(...) }`
                            // الورقة أخدت ارتفاع الشاشة كله وصف الأزرار (واتساب · انسخ
                            // الروشتة · إغلاق) مبقاش بيتحسب خالص: C19 أحمر على الست لينات
                            // اللي حكمت في رن 52613349892، ونفس اللينة عدّته في رن
                            // 52572420916 قبل التغيير. البانل دلوقتي `matchParentSize()`
                            // في الـBox والمحتوى شقيقه، فمقاس الورقة بييجي من الـBox زي
                            // ما كان مع `GlassBackdrop`.
                            Box(Modifier.fillMaxSize()) {
                                FrostedPanel(Modifier.matchParentSize(), shape = RectangleShape, edgeLine = false) {}
                                PrescriptionView(state, rx, onClose = { viewing = null })
                            }
                        }
                    }
                }
            }
        }
        // تاب مقفول على الحساب ده مش تاب فاضي: رسالة الصلاحية كفاية. «الزيارات» مش
        // مقفول لأي حساب بقى (بيتعرض بلا أسعار)، فقايمة فاضية فيه بتقول «مفيش حاجة».
        val locked = (tab == "payments" || tab == "discounts") && !canMoney
        if (!locked && empty(tab, visits.size, pays.size, discs.size + visitDiscs.size, fus.size, rxs.size) && !(tab == "rx" && !rxsLoaded)) {
            Text(
                "مفيش حاجة في التاب ده لسه",
                Modifier.padding(top = 8.dp),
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
    count: String,
    current: String,
    onTab: (String) -> Unit
) {
    val on = current == id
    // التاب المفعّل بيتكتب في شجرة الشاشة (`selected` + دوره تاب)، لأن الاتنين
    // (المفعّل والمقفول) بيطلعوا من uiautomator بنفس الصنف. من غير العلامة دي الفحص
    // كان بيستنتج «التاب مفتحش» من محتوى تاب تاني — والحكم بالاستنتاج بيسقط شاشة
    // سليمة، وده اللي حصل في C21e على api29.
    val mark = Modifier.semantics {
        this.selected = on
        role = Role.Tab
    }
    if (on) {
        androidx.compose.material3.Button(onClick = { onTab(id) }, modifier = mark) {
            Text("$label ($count)", maxLines = 1, softWrap = false)
        }
    } else {
        OutlinedButton(onClick = { onTab(id) }, modifier = mark) {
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
    repo: com.drbadr.myclinic.core.ClinicRepo? = null,
    creditVisits: Set<String> = emptySet()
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
                    // زيارة صافيها سالب = سطر خصم قديم: «خصم 1,000 ج.م» مش «1,000 ج.م».
                    Money.visitNetText(Money.piastersOf(net)),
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
                // **«زايد X» قراره ٢٩/١٢**: عمود «الباقي» في الصفحة بيكتب الزيادة باسمها،
                // وفي التطبيق السطر ده هو اللي بيقولها جنب الزيارة نفسها. «مسدد» و«فاضل»
                // ليهم سطرهم في كشف الحساب، فمابيتكرروش هنا — اللي بيتقال هنا الزيادة بس.
                // **«زايد X» بنفس قاعدة الكشف** (طلبه ٢٩/١٢ 19:21): السطر ده كان بيتكتب
                // لما `paid > net` بس، فزيارة صافيها صفر وعليها دفعة ٦٠٠ كانت بتطلع
                // «زايد ٦٠٠» والمريض لسه عليه فلوس — نفس الغلطة اللي اتشالت من الكشف.
                if (repo != null && v.id in creditVisits) {
                    Text(
                        com.drbadr.myclinic.core.Money(repo).visitStateText(v),
                        style = androidx.compose.ui.text.TextStyle(fontSize = TS.meta),
                        fontWeight = FontWeight.Bold,
                        color = pal.warn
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
                "خصم " + Fmt.money(disc),
                Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = pal.accent
            )
        }
    }
}
