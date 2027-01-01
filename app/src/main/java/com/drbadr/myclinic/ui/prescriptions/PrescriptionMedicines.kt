package com.drbadr.myclinic.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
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
import com.drbadr.myclinic.core.Drug
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.drugPickerView
import com.drbadr.myclinic.ui.GlassAlertDialog

/**
 * قايمة الأدوية المحفوظة (SPEC 4.9): بتفلتر بالعربي وانت بتكتب (أي جزء من الاسم)،
 * وكل دوا جنبه جرعته المحفوظة، والدوس عليه بيحطه في الروشتة.
 * تحت القايمة سطر «+ إضافة «اللي مكتوب» لقائمة الأدوية»، ومسح الدوا بيسأل الأول
 * والنص اللي في خانة الدوا مبيتمسحش بعد الحذف.
 *
 * القايمة نفسها في السحابة (`drugs`) — بقت تتقرا من المستودع بدل ليستة في الجلسة،
 * فاللي الدكتور بيضيفه على الصفحة بيظهر هنا، واللي بيضيفه هنا بيفضل بعد ما يقفل التطبيق.
 * الفلترة بتستخدم تطبيع العربي في `core/ArabicSearch.kt`: «احمد» بيلاقي «أحمد»،
 * زي بحث الهيدر — قبل كده القايمة كانت `contains` بالحرف فالدوا اللي مكتوب بهمزة
 * ماكانش بيتلاقى.
 */
@Composable
fun MedicinePicker(
    state: AppState,
    query: String,
    onPick: (Drug) -> Unit
) {
    val store = RxStore.of(state)
    // **P27:** القايمة في المستودع (ليستة عادية مش observable)، فالقراية من غير أي
    // حالة Compose بتتقرا معاها مابتتعملش تاني بعد الإضافة أو المسح: سطر «+ إضافة»
    // بيفضل معروض والدوا ما بيظهرش. نفس اللي `MedicinesCard` في الإعدادات بيعمله:
    // عدّاد محلي + عدّاد التطبيق، والقراية `remember` عليهم.
    var localRev by remember { mutableStateOf(0) }
    val appRev = state.revision
    val all = remember(appRev, localRev) { store.medicines(state) }
    val view = drugPickerView(all, query)
    val q = view.typed
    val found = view.found
    var askDelete by remember { mutableStateOf<Drug?>(null) }
    var note by remember { mutableStateOf<String?>(null) }

    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(Modifier.padding(8.dp)) {
            if (found.isEmpty()) {
                Text(
                    if (q.isEmpty()) "قائمة الأدوية فاضية لسه." else "مفيش دواء بالاسم ده في القايمة.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            found.forEach { m ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).clickable { onPick(m) }) {
                        Text(
                            if (m.active) m.name else m.name + " (متوقف)",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(m.dose, style = MaterialTheme.typography.bodyMedium)
                    }
                    IconButton(onClick = { askDelete = m }) {
                        Icon(Icons.Filled.Delete, contentDescription = "مسح الدواء")
                    }
                }
            }
            // «+ إضافة» لما اللي مكتوب مش في القايمة — المطابقة بالتطبيع، مش بالحرف،
            // عشان «أوجمنتين» مايتضافش تاني جنب «اوجمنتين».
            if (view.offerAdd) {
                TextButton(onClick = {
                    val r = store.addMedicine(state, q, "")
                    note = if (r.state == WriteState.FAILED) "الدوا ماتضافش — جرّب تاني"
                    else "الدوا اتضاف للقايمة"
                    // بعد الكتابة: القايمة تتقرا تاني والسطر يختفي والدوا يظهر في نفس
                    // اللحظة. من غير السطرين دول الإضافة بتحصل في السحابة والشاشة
                    // بتفضل زي ما هي، فالدكتور يدوس تاني ويبقى عندنا دوا مكرر.
                    localRev++
                    state.bumpRevision()
                }) {
                    Text("+ إضافة «$q» لقائمة الأدوية")
                }
            }
            note?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }

    askDelete?.let { m ->
        GlassAlertDialog(
            destructive = true,
            onDismissRequest = { askDelete = null },
            title = { Text("تحذف الدواء ده؟") },
            text = { Text("تحذف «${m.name}» من قائمة الأدوية؟ مش هيرجع تاني.") },
            confirmButton = {
                TextButton(onClick = {
                    val r = store.deleteMedicine(state, m.id)
                    note = if (r.state == WriteState.FAILED) "الدوا ماتمسحش — جرّب تاني" else "الدوا اتمسح"
                    askDelete = null
                    // نفس السبب: المسح بيشيل من المستودع، والشاشة لازم تعيد القراية
                    // وإلا الدوا يفضل معروض بعد ما الدكتور قال «مسح».
                    localRev++
                    state.bumpRevision()
                }) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { askDelete = null }) { Text("إلغاء") } }
        )
    }
}
