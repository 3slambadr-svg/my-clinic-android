package com.drbadr.myclinic.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Patient

/**
 * أول خطوة في الروشتة: اختيار المريض (SPEC 4.9). بحث بالاسم أو بالتليفون،
 * والنتايج بتظهر وهو بيكتب، والدوس على المريض بيفتح الروشتة. مفيش مريض مختار = مفيش روشتة.
 */
@Composable
fun RxPatientPicker(
    patients: List<Patient>,
    onPick: (Patient) -> Unit,
    onClose: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val q = query.trim()
    val found = if (q.isEmpty()) patients else patients.filter {
        it.name.contains(q, ignoreCase = true) || it.phone.contains(q)
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "مريض الروشتة",
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(onClick = onClose) { Text("إلغاء") }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("ابحث بالاسم أو التليفون") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        if (found.isEmpty()) {
            Text(
                "مفيش مريض بالاسم أو الرقم ده. الروشتة لازم تبدأ بمريض من ملف المرضى.",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            found.forEach { p ->
                Card(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        .clickable { onPick(p) }
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(p.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                        Text(
                            if (p.phone.isBlank()) "ملوش رقم مسجّل" else p.phone,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}
