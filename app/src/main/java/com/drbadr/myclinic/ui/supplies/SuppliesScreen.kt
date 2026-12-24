package com.drbadr.myclinic.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.can

/**
 * «مستلزمات العيادة» (SPEC 2.5 و4.8): جواها شاشة «النواقص».
 * اسم البند في القايمة «مستلزمات العيادة» — «النواقص» هي الشاشة اللي جوه.
 */
@Composable
fun SuppliesTab(state: AppState) {
    val ready = state.identity as? IdentityState.Ready
    if (ready == null || !ready.can("expenses")) {
        SuppliesRefused(state, ready)
        return
    }
    val money = ready.can("accounts")
    val local = SuppliesLocal.of(state)
    val items = state.repo.supplies()
    // القراءة مرة واحدة عند فتح الشاشة — مش مع فتح التطبيق، ومفيش مستمعين.
    androidx.compose.runtime.LaunchedEffect(Unit) { local.load { } }
    val low = items.filter { local.needsOrder(it) }
    val requested = local.requestedItems(items)
    // «النواقص» بتتعرض على طول؛ الزرار بيفتح الأفعال (اتطلب / وصل / نقل) والطلب للاستور.
    var open by remember { mutableStateOf(false) }
    var moveItem by remember { mutableStateOf<String?>(null) }
    var payStore by remember { mutableStateOf<StoreDoc?>(null) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("مستلزمات العيادة", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("النواقص: ${low.size}", style = MaterialTheme.typography.bodyMedium)
            }
            Button(onClick = { open = !open }) { Text(if (open) "اقفل النواقص" else "افتح النواقص وابعت الطلب") }
        }

        if (!open && low.isNotEmpty()) {
            low.forEach { item ->
                Text(
                    "• ${item.name} — الكمية ${item.qty} · الحد الأدنى ${item.minQty}",
                    Modifier.padding(horizontal = 18.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        if (open) {
            if (low.isEmpty()) {
                Text("مفيش نواقص للاستور ده.", Modifier.padding(horizontal = 16.dp))
            } else {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = { local.requestAll(low) }) { Text("الكل اتطلب") }
                    OutlinedButton(onClick = { local.arriveAll(requested) }) { Text("الكل وصل") }
                    // اللي وصل بيخرج من النواقص لوحده (حالته `arrived`)، فالزرار القديم
                    // اللي كان بيصفّر قوايم الجلسة مابقاش ليه لازمة — بقى عدّاد.
                    Text("وصل: ${local.arrivedItems(items).size}", style = MaterialTheme.typography.bodyMedium)
                }
                low.forEach { item ->
                    SupplyRow(
                        item = item,
                        requested = item.status == "ordered",
                        onRequest = { local.request(item) },
                        onArrive = { local.arrive(item) },
                        onMove = { moveItem = item.id }
                    )
                }
            }
            if (requested.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Card(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("مطلوب طلبه · ${requested.size} استور", style = MaterialTheme.typography.titleMedium)
                        requested.forEach { Text("• ${it.name} (${it.qty})", style = MaterialTheme.typography.bodyMedium) }
                        Spacer(Modifier.height(8.dp))
                        StoreOrderButtons(state = state, local = local, items = requested)
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Card(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            Column(Modifier.padding(14.dp)) {
                Text("الاستورات (${local.stores.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (local.stores.isEmpty()) {
                    Text("مفيش استورات لسه", style = MaterialTheme.typography.bodyMedium)
                } else {
                    local.stores.forEach { s ->
                        val bal = local.balance(s.id)
                        val pays = local.pays.count { it.storeId == s.id }
                        Text(
                            text = s.name + if (money) {
                                if (bal < 0) " · دفعت زيادة ${Fmt.money(-bal)}" else " · عليا ${Fmt.money(bal)}"
                            } else "",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.fillMaxWidth().clickable { payStore = s }
                        )
                        Text(
                            "الدفعات ($pays)",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                AddStoreButton(local = local)
            }
        }
        Spacer(Modifier.height(14.dp))
    }

    payStore?.let { s -> StorePayDialog(local, s, money, onClose = { payStore = null }) }

    moveItem?.let { id ->
        val item = items.firstOrNull { it.id == id }
        if (item != null) MoveSupplyDialog(local = local, item = item, onClose = { moveItem = null })
    }
}

@Composable
fun SuppliesRefused(state: AppState, ready: IdentityState.Ready?) {
    Card(Modifier.fillMaxWidth().padding(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text("مستلزمات العيادة", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                "الحساب ده مش مسموح له بالمصروفات ومستلزمات العيادة. " +
                    "الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات.",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(12.dp))
            if (ready != null && ready.role == Role.ADMIN) {
                Button(onClick = { state.open(Route.Settings) }) { Text("افتح الإعدادات ← المستخدمين") }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { state.open(Route.Home) }) { Text("روح للرئيسية") }
                    TextButton(onClick = { state.open(Route.Settings) }) { Text("اطلب من الدكتور يفعّلها") }
                }
            }
        }
    }
}
