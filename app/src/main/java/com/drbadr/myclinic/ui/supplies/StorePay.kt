package com.drbadr.myclinic.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.WriteAttempt
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.ui.rememberRenewableWriteAttempt

/**
 * دفعات الاستور (SPEC ح8): «كان عليا / دفعت / يتبقى» وسجل الدفعات، وحذف دفعة بيرجّع الرصيد.
 * الرصيد مابيطبعش سالب: لو دفعت زيادة بيتكتب «دفعت زيادة X» مش «−X».
 * الأرقام بتظهر للي عنده صلاحية الحسابات بس (SPEC 3.2).
 */
@Composable
fun StorePayDialog(
    local: SuppliesLocal,
    store: StoreDoc,
    money: Boolean,
    // صلاحية تسجيل الدفعات — «الحسابات». اللي عنده «المصروفات» بس بيشوف السجل
    // والرسالة بتقوله إيه اللي ناقص، ومش بيلاقي خانة مبلغ ولا زرار دفع أصلاً.
    // نفس قاعدة دفعة المريض في `PaymentsScreen.kt:358`: الشاشة مابتفتحش الحوار.
    canPay: Boolean,
    // حذف دفعة بيمسح معاها مصروفها — فهو «حذف» (زي `ExpensesTab.kt:287`) فوق إنه فلوس.
    canDelete: Boolean,
    onClose: () -> Unit,
    // «الدفعات (N)» في الصفحة القديمة بتفتح سجل الدفعات للعرض بس (storeLog،
    // app.js:4529 و4645) — مش حوار دفع تاني. نفس الحوار، بس من غير خانة المبلغ
    // وزرار «سجّل دفعة» لما يبقى logOnly.
    logOnly: Boolean = false
) {
    var amount by rememberSaveable { mutableStateOf("") }
    // «ملاحظات» الدفعة: الصفحة بتحطها في ملاحظة المصروف اللي بيتسجل معاها
    // (`storePayModal` app.js:4583 → `addStorePay(..., d.note)`).
    var note by remember { mutableStateOf("") }
    var line by remember { mutableStateOf<String?>(null) }
    // معرّف الدفعة + حارس، بيتحفظوا مع الدوران: دوسة تانية مش دفعة تانية ومصروف تاني.
    // و"بتتجدّد": الحوار بيفضل مفتوح بعد الحفظ، فالدفعة اللي بعده سجل جديد — مش نفس
    // المعرّف بمحاولة اتقفلت.
    val attempt = rememberRenewableWriteAttempt("sp")
    var saving by remember { mutableStateOf(false) }
    // عدّاد بيتزوّد مع كل كتابة في الحوار نفسه — دفعة جديدة أو مسح دفعة. الأرقام
    // في `text` بتقراه، فأي كتابة بتعيد تركيبها. من غيره: تمسح دفعة من نفس
    // الحوار، الصف بيفضل معروض والرصيد زي ما هو — نفس غلطة الدفع بالظبط.
    var rev by remember { mutableIntStateOf(0) }
    // الدفعة اللي مستنية تأكيد مسح. مسح الدفعة بيمسح المصروف اللي اتسجل معاها، فمش
    // دوسة واحدة على أيقونة — وده نفس اللي التطبيق بيعمله في المصروفات.
    var confirmDelete by remember { mutableStateOf<StorePay?>(null) }
    // الأرقام بتتحسب جوه `text` مش فوقه. اللي فوق بيتحسب مرة عند تركيب الحوار،
    // وبعد الدفع الحوار بيعيد تركيب الـ`text` بس (عشان `line` اللي جواه) — فكان
    // بيفضل يقول «دفعت: 0» و«مفيش دفعات» وهو لسه مكتوب فيه «الدفعة اتسجلت في
    // المصروفات». الدكتور يشوف الدفعة اتدفعت والرصيد زي ما هو، ويدفع تاني.
    // الفحص P22 شافها على الجهاز في لانز 51941695327.
    val guard = rememberDirtyGuard(
        "" to amount,
        "" to note,
    )
    GlassAlertDialog(
        onDismissRequest = { guard.close(onClose) },
        title = { Text(store.name) },
        text = {
            val pays = remember(rev) {
                local.pays.filter { it.storeId == store.id }.sortedByDescending { it.at }
            }
            val paid = pays.sumOf { it.amount }
            val left = store.opening - paid
            Column {
                if (money) {
                    Text("كان عليا: ${Fmt.money(store.opening)}", style = MaterialTheme.typography.bodyLarge)
                    Text("دفعت: ${Fmt.money(paid)}", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        if (left < 0) "دفعت زيادة ${Fmt.money(-left)}" else "يتبقى: ${Fmt.money(left)}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                } else {
                    Text("أرقام الفلوس محتاجة صلاحية الحسابات.", style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(8.dp))
                if (!logOnly && !canPay) {
                    Text(
                        "تسجيل الدفعات محتاج صلاحية الحسابات. الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!logOnly && canPay) {
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("مبلغ الدفعة") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("ملاحظات") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(onClick = {
                        // دفعة الاستور فلوس خارجة ومصروفها معاها: معرّف واحد للمحاولة + حارس.
                        val a = attempt.value
                        if (!a.begin()) return@TextButton
                        saving = true
                        val v = Fmt.amount(amount)
                        if (v == null || v <= 0.0) {
                            a.end(); saving = false
                            line = "المبلغ لازم يبقى رقم أكبر من صفر"
                            return@TextButton
                        }
                        val r = local.addPay(store.id, v, java.time.Instant.now(), note, a.id)
                        if (r.state == WriteState.FAILED) {
                            // مفيش كتابة: الباب بيتفتح تاني عشان يصلّح ويجرّب، ومش بنقول «اتسجلت».
                            a.end(); saving = false
                            line = "الدفعة ماتسجلتش — الحفظ مرفوض في النسخة دي"
                            return@TextButton
                        }
                        // نجحت. المحاولة دي خلصت ومعرّفها اتحرق: الحوار بيفضل مفتوح عشان
                        // يسجّل دفعة تانية، والدفعة التانية سجل جديد بمعرّف جديد.
                        // قبل كده الحارس كان بيفضل مقفول بعد أول حفظ: دوسة تانية على
                        // «سجّل دفعة» كانت بتتبلع في صمت، وسطر «الدفعة اتسجلت» بتاع
                        // الأولى بيفضل على الشاشة — الرقم التاني يضيع ومحدش يعرف.
                        attempt.value = WriteAttempt.fresh("sp")
                        saving = false
                        line = "الدفعة اتسجلت في المصروفات"
                        amount = ""
                        note = ""
                        rev++
                    }, enabled = !saving) { Text("سجّل دفعة") }
                    line?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
                }
                Spacer(Modifier.height(8.dp))
                if (pays.isEmpty()) {
                    Text("مفيش دفعات للاستور ده.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text(if (logOnly) "سجل الدفعات (${pays.size})" else "سجل الدفعات", style = MaterialTheme.typography.titleMedium)
                    pays.forEach { p ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                Fmt.date(p.at) + " · " + (if (money) Fmt.money(p.amount) else "دفعة"),
                                Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (canDelete) {
                                IconButton(onClick = { confirmDelete = p }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "مسح الدفعة")
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { guard.close(onClose) }) { Text("إغلاق") } }
    )

    confirmDelete?.let { p ->
        DeleteStorePayDialog(
            pay = p,
            onCancel = { confirmDelete = null },
            onConfirm = {
                val r = runCatching { local.deletePay(p.id) }.getOrNull()
                line = when {
                    r == null -> "البناء ده قراءة فقط — مفيش مسح"
                    r.state == WriteState.FAILED -> "الدفعة ماتمسحتش — جرّب تاني"
                    else -> "الدفعة اتمسحت"
                }
                rev++
                confirmDelete = null
            }
        )
    }
}

/**
 * تأكيد مسح دفعة استور.
 *
 * المسح مش عملية على سطر واحد: الدفعة ليها مصروف اتسجل معاها في «المصروفات»
 * (`FirestoreRepo.deleteStorePay` بيمسح الاتنين)، و«دفعت / يتبقى» بيتحركوا. قبل كده
 * الأيقونة كانت بتمسح على طول من غير سؤال — دوسة بالغلط بتشيل فلوس من حساباته.
 */
@Composable
fun DeleteStorePayDialog(
    pay: StorePay,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    GlassAlertDialog(
        destructive = true,
        onDismissRequest = onCancel,
        title = { Text("مسح الدفعة") },
        text = {
            Text(
                "تحذف دفعة " + Fmt.money(pay.amount) + " بتاريخ " + Fmt.date(pay.at) + "؟\n" +
                    "هتتشال من سجل الدفعات ومن المصروفات كمان، و«دفعت / يتبقى» هيرجعوا زي قبلها."
            )
        },
        confirmButton = { TextButton(onClick = onConfirm) { Text("امسح") } },
        dismissButton = { TextButton(onClick = onCancel) { Text("إلغاء") } }
    )
}

/**
 * «+ مصروف» — مصروف على حساب الاستور (طلب الدكتور ٣١/١٢ ٦:٥٠: «مصروف اليوم»، والإجمالي
 * = كان عليا + مصروف اليوم، والرصيد يرحّل).
 *
 * **مابيكتبش في «المصروفات»**: الدفعة هي الفلوس الخارجة، والمصروف ده اللي اتأخر على
 * الدكتور. لو اتحسب في الاتنين، الحساب يعدّ الفلوس مرتين — وده اللي حذّر منه بالنص.
 */
@Composable
fun StoreBuyDialog(
    local: SuppliesLocal,
    store: StoreDoc,
    onClose: () -> Unit
) {
    var amount by rememberSaveable { mutableStateOf("") }
    var line by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var rev by remember { mutableIntStateOf(0) }
    val guard = rememberDirtyGuard("" to amount)
    GlassAlertDialog(
        onDismissRequest = { guard.close(onClose) },
        title = { Text("مصروف على " + store.name) },
        text = {
            val t = remember(rev) { local.totals(store.id) }
            Column {
                Text("كان عليا: ${Fmt.money(t.carried)}", style = MaterialTheme.typography.bodyLarge)
                Text("مصروف اليوم: ${Fmt.money(t.today)}", style = MaterialTheme.typography.bodyLarge)
                Text("الإجمالي: ${Fmt.money(t.total)}", style = MaterialTheme.typography.bodyLarge)
                Text("دفعت: ${Fmt.money(t.paid)}", style = MaterialTheme.typography.bodyLarge)
                Text(
                    if (t.left < 0) "دفعت زيادة ${Fmt.money(-t.left)}" else "يتبقى: ${Fmt.money(t.left)}",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    shape = dialogFieldShape(),
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("مصروف اليوم") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(
                    enabled = !saving,
                    onClick = {
                        val v = Fmt.amount(amount)
                        if (v == null || v <= 0.0) {
                            line = "المبلغ لازم يبقى رقم أكبر من صفر"
                            return@TextButton
                        }
                        saving = true
                        val r = local.addBuy(store.id, v, java.time.Instant.now().toString())
                        saving = false
                        if (r.state == WriteState.FAILED) {
                            line = "المصروف ماتسجلش — الحفظ مرفوض في النسخة دي"
                            return@TextButton
                        }
                        amount = ""
                        rev++
                        line = "اتسجل: ${Fmt.money(v)} — مصروف اليوم بقى ${Fmt.money(local.todaySpend(store.id))}"
                    }
                ) { Text("سجّل المصروف") }
                line?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium,
                         color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        confirmButton = { TextButton(onClick = { guard.close(onClose) }) { Text("إغلاق") } }
    )
}
