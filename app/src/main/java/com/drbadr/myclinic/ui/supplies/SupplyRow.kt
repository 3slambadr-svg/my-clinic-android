package com.drbadr.myclinic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Supply

/**
 * صنف في «النواقص» (SPEC 4.8 و ح6): الاسم، والكمية، والحد الأدنى، وحالته
 * (مطلوب / وصل)، وزرار «اتطلب» و«وصل». الأزرار في نفس السطر مش تحته.
 */
@Composable
fun SupplyRow(
    item: Supply,
    requested: Boolean,
    onRequest: () -> Unit,
    onArrive: () -> Unit,
    onMove: () -> Unit
) {
    Card(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 14.dp, top = 6.dp, bottom = 6.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = "الكمية ${item.qty} · الحد الأدنى ${item.minQty}" +
                        if (requested) " · مطلوب" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (item.low) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                TextButton(onClick = onRequest) { Text("اتطلب") }
                TextButton(onClick = onArrive) { Text("وصل") }
                TextButton(onClick = onMove) { Text("حوّله للتاني") }
            }
        }
    }
}
