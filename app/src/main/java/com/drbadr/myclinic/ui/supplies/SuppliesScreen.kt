package com.drbadr.myclinic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Reminders
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.can

/**
 * «مستلزمات العيادة» (SPEC 4.8 والقسم ح) وبالشكل اللي في التطبيق القديم
 * (`viewSupplies`، app.js:4437).
 *
 * الترتيب من فوق لتحت: «+ نقص جديد» · كارت الأرقام (مطلوب طلبه / اتطلب / وصل)
 * والتنبيه الجاي · كارت لكل استور فيه «كان عليا / دفعت / يتبقى» وأصنافه وأفعالها
 * · «وصل خلاص» · «أصناف من غير استور» · قايمة الاستورات.
 *
 * الرسالة بتفتح واتساب **العادي** على رقم الاستور، مش البزنس — القاعدة معكوسة
 * عن رسايل المرضى بالقصد (SPEC ح7)، والنص من `supplyTemplate` بتاع العيادة.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SuppliesTab(state: AppState) {
    val ready = state.identity as? IdentityState.Ready
    if (ready == null || !ready.can("expenses")) {
        SuppliesRefused(state, ready)
        return
    }
    val local = SuppliesLocal.of(state)
    // أرقام فلوس الاستور ورا صلاحية «الحسابات» زي الصفحة: اللي ماسك المستلزمات
    // ومش ماسك الحسابات بيشوف الأصناف والحالات، مش الأرصدة.
    val money = ready.can("accounts")
    // الكتابة على الفلوس حاجة تانية غير عرضها: دفعة الاستور بتحط مصروف في «المصروفات»
    // وبتحرك «يتبقى»، فمحتاجة «الحسابات» زي دفعة المريض بالحرف (`PaymentsScreen.kt:358`).
    // والحذف كمان عايز «حذف» زي مسح مصروف (`ExpensesTab.kt:287`): مسح دفعة بيمسح مصروفها معاها.
    val canPay = money
    val canDelete = money && ready.can("delete")
    val items = state.repo.supplies()
    // القراءة مرة واحدة عند فتح الشاشة — مش مع فتح التطبيق، ومفيش مستمعين.
    LaunchedEffect(Unit) { local.load { } }

    var message by remember { mutableStateOf<String?>(null) }
    var newItem by remember { mutableStateOf(false) }
    var editItem by remember { mutableStateOf<Supply?>(null) }
    var deleteItem by remember { mutableStateOf<Supply?>(null) }
    var newStore by remember { mutableStateOf(false) }
    var editStore by remember { mutableStateOf<StoreDoc?>(null) }
    var deleteStore by remember { mutableStateOf<StoreDoc?>(null) }
    var payStore by remember { mutableStateOf<StoreDoc?>(null) }
    var logStore by remember { mutableStateOf<StoreDoc?>(null) }
    var moveItem by remember { mutableStateOf<Supply?>(null) }
    var arriveAllAt by remember { mutableStateOf<StoreDoc?>(null) }
    var clearArrived by remember { mutableStateOf(false) }
    var templateOpen by remember { mutableStateOf(false) }
    // دفعة استور اتشال استورها، مستنية تأكيد مسح.
    var deletePay by remember { mutableStateOf<StorePay?>(null) }

    val pendingAll = local.pending(items)
    val orderedAll = local.ordered(items)
    val arrivedAll = local.arrived(items)
    val orphans = local.orphans(items)
    val orphanPays = local.orphanPays()

    Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("suppliesscreen:1")).padding(bottom = 16.dp)) {
        message?.let { line ->
            Card(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(line, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    TextButton(onClick = { message = null }) { Text("تمام") }
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "مستلزمات العيادة",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            // ترس «إعدادات القسم» زي الصفحة (app.js:4444): نص رسالة الواتساب.
            // الدكتور بس — ده كلام العيادة لاستوراتها، مش إعداد شخصي.
            if (ready.role == Role.ADMIN) {
                IconButton(onClick = { templateOpen = true }) {
                    Icon(Icons.Filled.Settings, contentDescription = "إعدادات القسم")
                }
            }
            Button(onClick = { newItem = true }) { Text("+ نقص جديد") }
        }

        // النهاردة يوم طلب؟ نفس كارت الصفحة (`supplyBannerHTML`، app.js:4421)، بس من غير
        // زرار: الزرار هناك كان بينقلك للمستلزمات وانت فيها. الأرقام من نفس اللي تحت.
        if (Reminders.suppliesDayNow() && pendingAll.isNotEmpty()) {
            val counts = local.stores.map { s -> s to local.pending(local.itemsOf(items, s.id)).size }
                .filter { it.second > 0 }
            SupplyCard {
                Text(
                    "النهاردة يوم طلب المستلزمات",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (counts.isEmpty()) "مفيش أصناف مطلوبة"
                    else "محتاج تطلب: " + counts.joinToString(" · ") { "${it.first.name} ${it.second}" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // كارت الأرقام + «+ استور جديد».
        SupplyCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SupplyStat("مطلوب طلبه", pendingAll.size.toString(), "${local.stores.size} استور", Modifier.weight(1f))
                SupplyStat("اتطلب", orderedAll.size.toString(), "مستني يوصل", Modifier.weight(1f))
                SupplyStat(
                    "وصل", arrivedAll.size.toString(),
                    if (arrivedAll.isEmpty()) "لسه" else "تقدر تشيلهم",
                    Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            // «التنبيه الجاي: الأربع 9 بالليل» مابيتعرضش على الشاشة. الميعاد نفسه زي ما
            // هو: التنبيه بيطلع من `Reminders.suppliesReminder` الأربع والسبت ٩ بالليل —
            // اللي اتشال هو السطر اللي بيعرض الميعاد، مش التنبيه.
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { newStore = true }) { Text("+ استور جديد") }
        }

        // كارت لكل استور.
        local.stores.forEach { s ->
            val storeItems = local.itemsOf(items, s.id)
            val notArrived = storeItems.filter { SupplyState.of(it.status) != SupplyState.ARRIVED }
            val need = local.pending(storeItems)
            val pays = local.paysOf(s.id)
            SupplyCard {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        s.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { editStore = s }) {
                        Icon(Icons.Filled.Edit, contentDescription = "تعديل الاستور")
                    }
                    if (canDelete) {
                        IconButton(onClick = { deleteStore = s }) {
                            Icon(Icons.Filled.Delete, contentDescription = "مسح الاستور")
                        }
                    }
                }
                if (s.whatsapp.isNotBlank()) {
                    androidx.compose.runtime.CompositionLocalProvider(
                        LocalLayoutDirection provides LayoutDirection.Ltr
                    ) {
                        Text(s.whatsapp, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (money) StoreMoneyBlock(s.opening, local.paid(s.id), local.left(s.id))
                // خط فاصل بين الهيدر (الاسم والرقم والفلوس) وأزرار الاستور.
                SupplyDivider()
                // الأزرار سطرين متوازنين، مش سطر واحد بيلف لوحده:
                // الكارت فيه **خمس** أزرار — «ابعت الطلب» و«تم الإرسال» (جوّه
                // `StoreOrderButtons`)، وبعدهم «+ دفعة» و«الدفعات» و«الكل وصل».
                // على 384dp العرض الداخلي 324dp، ونصوص الخمسة لوحدها 326dp بخط 14sp
                // (قيسوا بخط Noto Sans Arabic) — يعني سطر واحد مستحيل من غير قص كلمة.
                // فالتقسيم مقصود: سطر للأوامر، وسطر للسجل والفلوس — ومفيش زرار لوحده.
                Row(
                    Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (need.isNotEmpty()) {
                        StoreOrderButtons(
                            local = local,
                            store = s,
                            items = need,
                            onDone = { message = it; state.bumpRevision() }
                        )
                    } else {
                        Text(
                            "مفيش أصناف مطلوبة",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (canPay) StoreBtn("+ دفعة") { payStore = s }
                    // «الدفعات (N)» سجل، مش دفعة جديدة — نفس زرار الصفحة (app.js:4529).
                    StoreBtn("الدفعات (${pays.size})") { logStore = s }
                    if (notArrived.isNotEmpty()) StoreBtn("الكل وصل") { arriveAllAt = s }
                }
                // الصفوف: اللي لسه ما وصلش، **و** اللي وصل وتحت الحد الأدنى (محتاج
                // يتطلب تاني). القاعدة من `Reminders.supplyNeeded` — نفس اللي التذكير
                // والشارة والعدّاد بيقروا بيها، فالتنبيه مايجيبش اسم صنف مش على الشاشة.
                val shown = storeItems.filter {
                    SupplyState.of(it.status) != SupplyState.ARRIVED || Reminders.supplyNeeded(it)
                }
                // خط فاصل بين أزرار الاستور وقايمة بنوده.
                SupplyDivider()
                if (shown.isEmpty()) {
                    Text(
                        "مفيش نواقص للاستور ده.",
                        Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    shown.forEachIndexed { i, item ->
                        SupplyRow(
                            item = item,
                            onRequest = {
                                local.request(item)
                                state.bumpRevision()
                                message = "اتسجل «اتطلب» — ${item.name}"
                            },
                            onArrive = {
                                local.arrive(item)
                                state.bumpRevision()
                                message = "اتسجل إنه وصل — ${item.name}"
                            },
                            onMove = { moveItem = item },
                            onEdit = { editItem = item },
                            onDelete = { deleteItem = item }
                        )
                        // خط فاصل بين كل بند وبند — ومش بعد آخر بند (كان هيبان كخط تحت القايمة).
                        if (i != shown.lastIndex) SupplyDivider()
                    }
                }
            }
        }

        if (arrivedAll.isNotEmpty()) {
            SupplyCard {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "وصل خلاص (${arrivedAll.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(onClick = { clearArrived = true }) { Text("شيل اللي وصل") }
                }
                SupplyDivider()
                arrivedAll.forEachIndexed { i, item ->
                    ArrivedSupplyRow(
                        item = item,
                        storeName = local.storeName(item.storeId),
                        onBack = {
                            local.back(item)
                            state.bumpRevision()
                            message = "رجّعته مطلوب — ${item.name}"
                        },
                        onDelete = { deleteItem = item }
                    )
                    if (i != arrivedAll.lastIndex) SupplyDivider()
                }
            }
        }

        if (orphans.isNotEmpty()) {
            SupplyCard {
                Text(
                    "أصناف من غير استور (${orphans.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "دي أصناف كان استورها اتشال — محفوظة زي ما هي، اختار لها استور عشان تدخل في رسالة الطلب.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SupplyDivider()
                orphans.forEachIndexed { i, item ->
                    OrphanSupplyRow(
                        item = item,
                        onAssign = { moveItem = item },
                        onDelete = { deleteItem = item }
                    )
                    if (i != orphans.lastIndex) SupplyDivider()
                }
            }
        }

        // دفعات استورات اتمسحت: الاستور مالوش كارت، فالسجل كان بيختفي من الشاشة
        // وهو لسه في «المصروفات». نفس فكرة «أصناف من غير استور» فوق.
        if (orphanPays.isNotEmpty()) {
            SupplyCard {
                Text(
                    "دفعات استورات اتشالت (${orphanPays.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "الاستور بتاعها اتشال، والدفعات لسه محسوبة في المصروفات. " +
                        "دي كلها هنا عشان تقدر تشوفها وتشيل اللي مش صح.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                orphanPays.forEach { p ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            Fmt.date(p.at) + " · " +
                                (if (money) Fmt.money(p.amount) else "دفعة") + " · استور مش موجود",
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (canDelete) {
                            IconButton(onClick = { deletePay = p }) {
                                Icon(Icons.Filled.Delete, contentDescription = "مسح الدفعة")
                            }
                        }
                    }
                }
            }
        }

        SupplyCard {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "الاستورات (${local.stores.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = { newStore = true }) { Text("+ استور جديد") }
            }
        }
    }

    if (templateOpen) {
        SupplyTemplateDialog(
            local = local,
            onClose = { templateOpen = false },
            onSaved = { line -> message = line; templateOpen = false; state.bumpRevision() }
        )
    }

    if (newItem) {
        SupplyItemDialog(
            state = state, local = local, existing = null, defaultStoreId = "",
            onClose = { newItem = false },
            onSaved = { line -> message = line; newItem = false; state.bumpRevision() }
        )
    }
    editItem?.let { item ->
        SupplyItemDialog(
            state = state, local = local, existing = item, defaultStoreId = item.storeId,
            onClose = { editItem = null },
            onSaved = { line -> message = line; editItem = null; state.bumpRevision() }
        )
    }
    if (newStore) {
        StoreDialog(
            state = state, local = local, existing = null, canSetOpening = money,
            onClose = { newStore = false },
            onSaved = { line ->
                message = line; newStore = false; state.bumpRevision(); local.load { }
            }
        )
    }
    editStore?.let { s ->
        StoreDialog(
            state = state, local = local, existing = s, canSetOpening = money,
            onClose = { editStore = null },
            onSaved = { line ->
                message = line; editStore = null; state.bumpRevision(); local.load { }
            }
        )
    }

    payStore?.let { s ->
        StorePayDialog(local, s, money, canPay = canPay, canDelete = canDelete, onClose = { payStore = null })
    }
    logStore?.let { s ->
        StorePayDialog(local, s, money, canPay = canPay, canDelete = canDelete, onClose = { logStore = null }, logOnly = true)
    }

    moveItem?.let { item ->
        MoveSupplyDialog(
            local = local, item = item,
            onClose = { moveItem = null },
            onMoved = { line -> message = line; moveItem = null; state.bumpRevision() }
        )
    }

    deleteItem?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteItem = null },
            title = { Text("حذف الصنف") },
            text = { Text("تشيل «${item.name}» من النواقص؟") },
            confirmButton = {
                TextButton(onClick = {
                    local.deleteItem(item.id)
                    state.bumpRevision()
                    message = "الصنف اتشال"
                    deleteItem = null
                }) { Text("امسح") }
            },
            dismissButton = { TextButton(onClick = { deleteItem = null }) { Text("إلغاء") } }
        )
    }

    deleteStore?.let { s ->
        val its = local.itemsOf(items, s.id)
        val other = local.stores.firstOrNull { it.id != s.id }
        AlertDialog(
            onDismissRequest = { deleteStore = null },
            title = { Text("مسح الاستور") },
            // الحوار عنوان وزرارين وبس: «امسح» / «إلغاء». الفقرة اللي كانت بتشرح نقل
            // الأصناف ومصير الدفعات اتشالت — واللي بيحصل فعلاً زي ما هو في `onClick`
            // تحته، والرسالة بعده بتقول اللي حصل.
            confirmButton = {
                TextButton(onClick = {
                    its.forEach { item -> local.setStore(item, other?.id ?: "") }
                    local.deleteStore(s.id)
                    state.bumpRevision()
                    local.load { }
                    val movedPays = local.paysOf(s.id).size
                    message = when {
                        its.isEmpty() -> "الاستور اتشال" +
                            if (movedPays == 0) "" else " — ${movedPays} دفعة بقت تحت «دفعات استورات اتشالت»"
                        other != null -> "الاستور اتشال وأصنافه اتنقلت لـ ${other.name}"
                        else -> "الاستور اتشال والأصناف بقت من غير استور"
                    }
                    deleteStore = null
                }) { Text("امسح") }
            },
            dismissButton = { TextButton(onClick = { deleteStore = null }) { Text("إلغاء") } }
        )
    }

    arriveAllAt?.let { s ->
        val list = local.itemsOf(items, s.id).filter { SupplyState.of(it.status) != SupplyState.ARRIVED }
        AlertDialog(
            onDismissRequest = { arriveAllAt = null },
            title = { Text("الكل وصل") },
            text = { Text("تعلّم ${Ar.items(list.size)} عند ${s.name} إنهم وصلوا؟") },
            confirmButton = {
                TextButton(onClick = {
                    local.arriveAll(list)
                    state.bumpRevision()
                    message = if (list.size == 1) "صنف واحد اتسجل واصل" else "${Ar.items(list.size)} اتسجلوا واصلين"
                    arriveAllAt = null
                }) { Text("أيوه") }
            },
            dismissButton = { TextButton(onClick = { arriveAllAt = null }) { Text("إلغاء") } }
        )
    }

    if (clearArrived) {
        AlertDialog(
            onDismissRequest = { clearArrived = false },
            title = { Text("شيل اللي وصل") },
            text = { Text(if (arrivedAll.size == 1) "تشيل صنف واحد وصل من القايمة؟" else "تشيل ${Ar.items(arrivedAll.size)} وصلوا من القايمة؟") },
            confirmButton = {
                TextButton(onClick = {
                    arrivedAll.forEach { local.deleteItem(it.id) }
                    state.bumpRevision()
                    message = "اتشالوا"
                    clearArrived = false
                }) { Text("امسح") }
            },
            dismissButton = { TextButton(onClick = { clearArrived = false }) { Text("إلغاء") } }
        )
    }

    deletePay?.let { p ->
        DeleteStorePayDialog(
            pay = p,
            onCancel = { deletePay = null },
            onConfirm = {
                val r = runCatching { local.deletePay(p.id) }.getOrNull()
                state.bumpRevision()
                message = when {
                    r == null -> "البناء ده قراءة فقط — مفيش مسح"
                    r.state == WriteState.FAILED -> "الدفعة ماتمسحتش — جرّب تاني"
                    else -> "الدفعة اتمسحت"
                }
                deletePay = null
            }
        )
    }
}

/** كارت في شاشة المستلزمات — نفس شكل كروت الحسابات. */
@Composable
fun SupplyCard(content: @Composable () -> Unit) {
    // نفس كارت تاب التقارير بالحرف (`CardBox` هناك = `ClinicCard`): زجاج شفاف، حد
    // أبيض رفيع، نصف قطر 16، حشو 16. كان `Card` عادي بسطح مصمت، فالمستلزمات كانت
    // عيلة بصرية تانية جنب باقي الشاشات.
    ClinicCard { content() }
}

@Composable
private fun SupplyStat(label: String, value: String, hint: String, modifier: Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(hint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * شاشة الرفض: سبب حقيقي + فعل + زرار، والشاشة بتفضل مفتوحة (SPEC 3.2).
 * صلاحية «المصروفات» هي اللي بتفتح القسم ده زي الصفحة.
 */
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
