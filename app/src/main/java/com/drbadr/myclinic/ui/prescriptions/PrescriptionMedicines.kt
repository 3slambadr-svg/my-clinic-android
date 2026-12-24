package com.drbadr.myclinic.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** دوا محفوظ: الاسم والجرعة اللي بتتملا لوحدها لما الدكتور يختاره. */
class Medicine(var name: String, var dose: String)

/**
 * قايمة الأدوية المحفوظة (SPEC 4.9): بتفلتر بالعربي وانت بتكتب (أي جزء من الاسم)،
 * وكل دوا جنبه جرعته المحفوظة، والدوس عليه بيحطه في الروشتة.
 * تحت القايمة سطر «+ إضافة «اللي مكتوب» لقائمة الأدوية»، ومسح الدوا بيسأل الأول
 * والنص اللي في خانة الدوا مبيتمسحش بعد الحذف.
 */
@Composable
fun MedicinePicker(
    store: RxStore,
    query: String,
    onPick: (Medicine) -> Unit
) {
    val q = query.trim()
    val found = if (q.isEmpty()) store.medicines.toList()
    else store.medicines.filter { it.name.contains(q, ignoreCase = true) }
    var askDelete by remember { mutableStateOf<Medicine?>(null) }

    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(Modifier.padding(8.dp)) {
            if (found.isEmpty()) {
                Text(
                    if (q.isEmpty()) "قائمة الأدوية فاضية لسه." else "مفيش دوا بالاسم ده في القايمة.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            found.take(8).forEach { m ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).clickable { onPick(m) }) {
                        Text(m.name, style = MaterialTheme.typography.bodyLarge)
                        Text(m.dose, style = MaterialTheme.typography.bodyMedium)
                    }
                    IconButton(onClick = { askDelete = m }) {
                        Icon(Icons.Filled.Delete, contentDescription = "مسح من قائمة الأدوية")
                    }
                }
            }
            if (q.isNotEmpty() && store.medicines.none { it.name.equals(q, ignoreCase = true) }) {
                TextButton(onClick = { store.medicines.add(Medicine(q, "")) }) {
                    Text("+ إضافة «$q» لقائمة الأدوية")
                }
            }
        }
    }

    askDelete?.let { m ->
        AlertDialog(
            onDismissRequest = { askDelete = null },
            title = { Text("حذف من قائمة الأدوية؟") },
            text = { Text("تحذف «${m.name}» من قائمة الأدوية؟ مش هيرجع تاني.") },
            confirmButton = {
                TextButton(onClick = {
                    store.medicines.removeAll { it.name == m.name }
                    askDelete = null
                }) { Text("امسح") }
            },
            dismissButton = { TextButton(onClick = { askDelete = null }) { Text("رجوع") } }
        )
    }
}
