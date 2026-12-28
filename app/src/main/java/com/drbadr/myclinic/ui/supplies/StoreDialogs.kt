package com.drbadr.myclinic.ui

import android.content.ActivityNotFoundException
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.Wa

/**
 * حشو زرار الاستور: 8dp أفقي و6dp رأسي بدل 24dp بتاعة Material. الكارت فيه خمس
 * أزرار على عرض داخلي 324dp (شاشة 384dp) — بحشو Material الافتراضي الخمسة كانوا
 * بيلفّوا على تلات سطور، و«الكل وصل» كان بيقع لوحده.
 */
internal val StoreBtnPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 6.dp)

/** زرار الاستور المضغوط: نص 12sp سطر واحد، والحشو اللي فوق. */
@Composable
fun StoreBtn(text: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, contentPadding = StoreBtnPadding) {
        Text(text, style = TextStyle(fontSize = 12.sp), maxLines = 1, softWrap = false)
    }
}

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

    // حشو أفقي 8dp وخط 12sp: «ابعت الطلب (N)» و«تم الإرسال» لازم يدخلوا سطر واحد
    // على 384dp مع باقي أزرار الاستور. بحشو M3 الافتراضي (24dp) الكلمة لوحدها بتاخد
    // 146dp، والكارتين كانوا بيلفّوا على تلات سطور.
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Button(contentPadding = StoreBtnPadding, onClick = {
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
        }) { Text("ابعت الطلب (${items.size})", style = TextStyle(fontSize = 12.sp), maxLines = 1, softWrap = false) }
        OutlinedButton(contentPadding = StoreBtnPadding, onClick = { confirmSent = true }) {
            Text("تم الإرسال", style = TextStyle(fontSize = 12.sp), maxLines = 1, softWrap = false)
        }
    }
    line?.let {
        Spacer(Modifier.height(4.dp))
        Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    if (confirmSent) {
        AlertDialog(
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
    AlertDialog(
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
                        onClick = {
                            local.setStore(item, s.id)
                            local.back(item)
                            onMoved("اتحوّل لـ ${s.name} — رجع مطلوب")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(s.name) }
                }
                if (item.storeId.isNotBlank()) {
                    TextButton(onClick = {
                        local.setStore(item, "")
                        local.back(item)
                        onMoved("بقى من غير استور")
                    }) { Text("من غير استور") }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
    )
}
