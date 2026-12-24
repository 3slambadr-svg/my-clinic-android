package com.drbadr.myclinic.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Supply

/** رسالة الطلب للاستور: الأصناف والكميات. النص بيتقرا من نفس القايمة اللي على الشاشة. */
fun orderText(items: List<Supply>): String = buildString {
    appendLine("طلبات مستلزمات:")
    items.forEach { appendLine("• ${it.name} — الكمية ${it.qty}") }
}.trim()

/**
 * إرسال الطلب للاستور على واتساب (SPEC ح7 و ن6).
 *
 * القاعدة معكوسة عن رسايل المرضى بالقصد: رسايل المرضى من واتساب بزنس (com.whatsapp.w4b)،
 * والمستلزمات من واتساب العادي (com.whatsapp). ممنوع حد «يصلّحها» ويرجّعها بزنس.
 */
@Composable
fun StoreOrderButtons(state: AppState, local: SuppliesLocal, items: List<Supply>) {
    val ctx = LocalContext.current
    var line by remember { mutableStateOf<String?>(null) }
    var sent by remember { mutableStateOf(false) }
    val store = local.stores.firstOrNull { it.whatsapp.isNotBlank() }

    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (store == null) {
                    line = "مفيش استور متسجل برقم واتساب — سجّل الاستور الأول"
                } else {
                    val intl = international(store.whatsapp)
                    if (intl == null) {
                        line = "رقم الاستور مش صالح للإرسال"
                    } else {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://wa.me/$intl?text=${Uri.encode(orderText(items))}")
                        ).setPackage("com.whatsapp")
                        try {
                            ctx.startActivity(intent)
                            line = "الرسالة اتفتحت في واتساب — دوس إرسال جوه واتساب"
                        } catch (e: ActivityNotFoundException) {
                            line = "واتساب مش متسطب على التليفون — مفيش رسالة اتبعتت"
                        }
                    }
                }
            }) { Text("ابعت الطلب على واتساب") }
            if (!sent) {
                OutlinedButton(onClick = {
                    sent = true
                    line = "الطلب اتعلّم إنه اتبعت"
                }) { Text("تم الإرسال") }
            }
        }
        line?.let {
            Spacer(Modifier.height(6.dp))
            Text(it, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** إضافة استور: اسم + رقم واتساب + رصيد افتتاحي «كان عليا» (SPEC ح2). */
@Composable
fun AddStoreButton(local: SuppliesLocal) {
    var open by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var opening by remember { mutableStateOf("") }
    var line by remember { mutableStateOf<String?>(null) }

    OutlinedButton(onClick = { open = true }) { Text("+ استور") }
    line?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }

    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text("استور جديد") },
            text = {
                Column {
                    OutlinedTextField(name, { name = it }, label = { Text("اسم الاستور") }, singleLine = true)
                    OutlinedTextField(phone, { phone = it }, label = { Text("رقم واتساب") }, singleLine = true)
                    OutlinedTextField(opening, { opening = it }, label = { Text("كان عليا (اختياري)") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amount = opening.trim().toDoubleOrNull() ?: 0.0
                    if (name.isBlank()) {
                        line = "اسم الاستور مطلوب"
                    } else {
                        local.addStore(name.trim(), phone.trim(), amount)
                        line = "الاستور اتضاف: ${name.trim()}"
                        name = ""; phone = ""; opening = ""
                        open = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { open = false }) { Text("إلغاء") } }
        )
    }
}

/** نقل صنف من استور لاستور (SPEC ح5): الصنف ليه استور واحد، والنقل بيتسجل حركة. */
@Composable
fun MoveSupplyDialog(local: SuppliesLocal, item: Supply, onClose: () -> Unit) {
    val options = listOf<StoreDoc?>(null) + local.stores
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("نقل ${item.name}") },
        text = {
            Column {
                Text("هينقل من: " + (local.storeOf[item.id]?.let { id -> local.stores.firstOrNull { it.id == id }?.name } ?: "من غير استور"))
                Spacer(Modifier.height(6.dp))
                if (options.size == 1) Text("مفيش استور تاني متسجل — ضيف استور الأول.")
                options.forEach { s ->
                    TextButton(onClick = {
                        val from = local.storeOf[item.id]?.let { id -> local.stores.firstOrNull { it.id == id }?.name }
                        if (s == null) local.storeOf.remove(item.id) else local.storeOf[item.id] = s.id
                        local.move(item.name, from, s?.name)
                        onClose()
                    }) { Text(if (s == null) "من غير استور" else s.name) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("إغلاق") } }
    )
}
