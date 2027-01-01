package com.drbadr.myclinic.ui

import android.content.ActivityNotFoundException
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.Wa

/**
 * إرسال الطلب للاستور على واتساب (SPEC ح7 و ن6).
 *
 * القاعدة معكوسة عن رسايل المرضى بالقصد: رسايل المرضى من واتساب بزنس
 * (`com.whatsapp.w4b`)، والمستلزمات من واتساب العادي (`com.whatsapp`).
 * ممنوع حد «يصلّحها» ويرجّعها بزنس.
 *
 * النص من `supplyTemplate` بتاع العيادة، والأصناف اللي حالتها «مطلوب» بس —
 * نفس `supplyMessage` في الصفحة.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreOrderButtons(
    local: SuppliesLocal,
    store: StoreDoc,
    items: List<Supply>,
    onDone: (String) -> Unit
) {
    val ctx = LocalContext.current
    var line by remember { mutableStateOf<String?>(null) }
    var confirmSent by remember { mutableStateOf(false) }

    // الزرارين في صف ثابت بدون وزن: «ابعت الطلب (N)» بياخد اللي محتاجه، و«تم الإرسال»
    // بيتزنق في اللي فاضل — وعند 2.0 مفيش فاضل. `FlowRow` بينزل التاني سطر لوحده.
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(onClick = {
            val intent = Wa.intent(store.whatsapp, local.orderText(store.id, items), business = false)
            if (intent == null) {
                line = "مفيش رقم واتساب للاستور ده"
            } else {
                try {
                    ctx.startActivity(intent)
                    line = "لو الرسالة اتبعتت، دوس «تم الإرسال»"
                } catch (e: ActivityNotFoundException) {
                    // الرفض لازم يقول إن مفيش رسالة اتبعتت — مش يسكت (SPEC ح7).
                    line = "مفيش واتساب على الجهاز — مفيش رسالة اتبعتت"
                }
            }
        }) { Text("ابعت الطلب (${items.size})") }
        OutlinedButton(onClick = { confirmSent = true }) { Text("تم الإرسال") }
    }
    line?.let {
        Spacer(Modifier.height(4.dp))
        Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    if (confirmSent) {
        GlassAlertDialog(
            onDismissRequest = { confirmSent = false },
            title = { Text("تم الإرسال") },
            text = { Text("تحوّل ${Ar.items(items.size)} لـ «اتطلب»؟") },
            confirmButton = {
                TextButton(onClick = {
                    local.requestAll(items)
                    confirmSent = false
                    onDone(if (items.size == 1) "صنف واحد بقى «اتطلب»" else "${Ar.items(items.size)} بقوا «اتطلب»")
                }) { Text("أيوه") }
            },
            dismissButton = { TextButton(onClick = { confirmSent = false }) { Text("إلغاء") } }
        )
    }
}

/**
 * نقل صنف من استور لاستور (SPEC ح5): الصنف ليه استور واحد، والنقل بيرجّعه «مطلوب»
 * وبيشيل تاريخ الإرسال — نفس `supplyMoveTo` في الصفحة (app.js:5091)، عشان الصنف
 * مايفضلش «اتطلب» بتاريخ قديم عند استور تاني.
 */
@Composable
fun MoveSupplyDialog(
    local: SuppliesLocal,
    item: Supply,
    onClose: () -> Unit,
    onMoved: (String) -> Unit
) {
    val options = local.stores.filter { it.id != item.storeId }
    GlassAlertDialog(
        onDismissRequest = onClose,
        title = { Text("تحويل الصنف") },
        text = {
            Column {
                Text(
                    "تحوّل «${item.name}» لأنهي استور؟",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(8.dp))
                if (options.isEmpty()) {
                    Text("مفيش استور تاني — ضيف استور الأول", style = MaterialTheme.typography.bodyMedium)
                }
                options.forEach { s ->
                    OutlinedButton(
                        shape = dialogButtonShape(),
                        onClick = {
                            // `setStore` وحده بيرجّعه «مطلوب» وبيفضّي تاريخ الإرسال ويسجّل
                            // الاستور اللي اتساب (`SupplyMove`) — نداء `back` تاني كان كتابة زيادة.
                            local.setStore(item, s.id)
                            onMoved("اتحوّل لـ ${s.name} — رجع مطلوب")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(s.name) }
                }
                if (item.storeId.isNotBlank()) {
                    TextButton(onClick = {
                        local.setStore(item, "")
                        onMoved("بقى من غير استور")
                    }) { Text("من غير استور") }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
    )
}
