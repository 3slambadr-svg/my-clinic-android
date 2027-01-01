package com.drbadr.myclinic.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Supply

/**
 * «نقل الباقي للمحل التاني» (طلب الدكتور 20/12، وSPEC ح5).
 *
 * الشاشة كان فيها نقل **صنف واحد** بس (`MoveSupplyDialog`)، فلما استور يقول «مش عندي
 * الحاجة دي» كان الدكتور ينقل الأصناف واحد واحد — عشر ضغطات وعشر حوارات على نفس القرار.
 *
 * اللي بيتنقل هو **الباقي**: أصناف الاستور اللي حالتها مش «وصل». اللي وصل خلاص
 * مابيتلمسش — البند بيفضل لحد ما الدكتور يأكد إنه وصل، والقرار ده مش بيتاخد عنه.
 *
 * والنقل بيرجّعهم «مطلوب» عشان يدخلوا في رسالة طلب الاستور الجديد: الحكم نفسه اللي
 * في `core/SupplyMove.kt` اللي `setSupplyStore` بيكتبه (الحالة، تاريخ الإرسال بيتفضّى،
 * والاستور اللي اتساب بيتسجل). فلوس الاستورين (كان عليا / دفعت / يتبقى) مالهاش علاقة
 * بالنقل: البند مش فلوس، والدفعات بتتسجل لوحدها.
 */
fun supplyTransferRest(items: List<Supply>, storeId: String): List<Supply> =
    items.filter { it.storeId == storeId && SupplyState.of(it.status) != SupplyState.ARRIVED }

/**
 * زرار «نقل الباقي» + حواره. بيظهر بس لما يبقى فيه حاجة تتنقل وفيه استور تاني،
 * عشان مايبقاش زرار بيفتح حوار فاضي (SPEC 1.5: ممنوع ضغطة من غير نتيجة).
 */
@Composable
fun TransferRestButton(
    local: SuppliesLocal,
    store: StoreDoc,
    items: List<Supply>,
    onDone: (String) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    val rest = supplyTransferRest(items, store.id)
    val others = local.stores.filter { it.id != store.id }
    if (rest.isEmpty() || others.isEmpty()) return

    OutlinedButton(onClick = { open = true }) { Text("نقل الباقي (${rest.size})") }
    if (!open) return

    GlassAlertDialog(
        onDismissRequest = { open = false },
        title = { Text("نقل الباقي") },
        text = {
            Column {
                Text(
                    "الباقي من «${store.name}»: ${Ar.items(rest.size)}.",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "الحالة بترجع «مطلوب» عند الاستور الجديد عشان الأصناف تدخل في رسالة الطلب. " +
                        "اللي وصل بيفضل زي ما هو، وفلوس الاستورين ما بتتغيّرش.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                others.forEach { s ->
                    OutlinedButton(
                        shape = dialogButtonShape(),
                        onClick = {
                            rest.forEach { item -> local.setStore(item, s.id) }
                            open = false
                            onDone(
                                if (rest.size == 1) "اتنقل صنف واحد لـ ${s.name} — رجع مطلوب"
                                else "اتنقل ${Ar.items(rest.size)} لـ ${s.name} — رجعوا مطلوب"
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(s.name) }
                }
            }
        },
        confirmButton = { TextButton(onClick = { open = false }) { Text("إلغاء") } }
    )
}
