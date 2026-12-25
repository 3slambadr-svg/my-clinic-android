package com.drbadr.myclinic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Supply

/** حالة الصنف كـ«pill» ملوّن — نفس `pill danger/warn/ok` في الصفحة. */
@Composable
fun SupplyPill(state: SupplyState) {
    val p = LocalPalette.current
    val (fg, bg) = when (state) {
        SupplyState.NEED -> p.danger to p.dangerWeak
        SupplyState.ORDERED -> p.warn to p.warnWeak
        SupplyState.ARRIVED -> p.ok to p.okWeak
    }
    Surface(shape = RoundedCornerShape(99.dp), color = bg) {
        Text(
            state.label,
            Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = fg,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * صنف في كارت الاستور (app.js:4475): الاسم، «× الكمية» وتحتها الملاحظات والحد الأدنى
 * وتاريخ الإرسال لو اتبعت، وحالته، والأفعال: «وصل» · «اتطلب» · «حوّله للتاني» ·
 * تعديل · حذف. الأفعال بتظهر حسب الحالة زي الصفحة، مش كلها في كل مرة.
 */
@Composable
fun SupplyRow(
    item: Supply,
    onRequest: () -> Unit,
    onArrive: () -> Unit,
    onMove: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val state = SupplyState.of(item.status)
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(item.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            Text(
                buildString {
                    append("× ")
                    append(item.qty)
                    if (item.minQty > 0) append(" · الحد الأدنى ").append(item.minQty)
                    if (item.orderedAt.isNotBlank()) {
                        append(" · اتبعت ")
                        append(runCatching { Fmt.date(java.time.Instant.parse(item.orderedAt)) }.getOrDefault(""))
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        SupplyPill(state)
        Spacer(Modifier.width(4.dp))
        if (state != SupplyState.ARRIVED) {
            TextButton(onClick = onArrive) { Text("وصل") }
        }
        if (state == SupplyState.NEED) {
            TextButton(onClick = onRequest) { Text("اتطلب") }
        }
        if (state != SupplyState.ARRIVED) {
            TextButton(onClick = onMove) { Text("حوّله للتاني") }
        }
        IconButton(onClick = onEdit) {
            Icon(Icons.Filled.Edit, contentDescription = "تعديل الصنف")
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, contentDescription = "حذف الصنف")
        }
    }
}

/**
 * صف في «وصل خلاص» (app.js:4495): الاسم، «× الكمية · الاستور»، حالته،
 * «رجّعه مطلوب» وحذف.
 */
@Composable
fun ArrivedSupplyRow(
    item: Supply,
    storeName: String,
    onBack: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(item.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            Text(
                "× ${item.qty}" + if (storeName.isBlank()) "" else " · $storeName",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        SupplyPill(SupplyState.ARRIVED)
        Spacer(Modifier.width(4.dp))
        TextButton(onClick = onBack) { Text("رجّعه مطلوب") }
        IconButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, contentDescription = "حذف الصنف")
        }
    }
}

/**
 * صف في «أصناف من غير استور» (app.js:4521): «حدد استور» بيفتح التحويل،
 * والصنف بيفضل محفوظ زي ما هو لحد ما يتحدد.
 */
@Composable
fun OrphanSupplyRow(
    item: Supply,
    onAssign: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(item.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            Text(
                "× ${item.qty}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        SupplyPill(SupplyState.of(item.status))
        Spacer(Modifier.width(4.dp))
        TextButton(onClick = onAssign) { Text("حدد استور") }
        IconButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, contentDescription = "حذف الصنف")
        }
    }
}

/** «كان عليا / دفعت / يتبقى» — نفس `store-money` في الصفحة، و«دفعت زيادة» مش سالب. */
@Composable
fun StoreMoneyBlock(opening: Double, paid: Double, left: Double) {
    Row(
        Modifier.fillMaxWidth().padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StoreMoneyCell("كان عليا", Fmt.money(opening), null)
        StoreMoneyCell("دفعت", Fmt.money(paid), null)
        StoreMoneyCell("يتبقى", Fmt.money(left), if (left < -0.001) "دفعت زيادة" else null)
    }
}

@Composable
private fun StoreMoneyCell(label: String, value: String, note: String?) {
    Column {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        if (note != null) {
            Text(note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
