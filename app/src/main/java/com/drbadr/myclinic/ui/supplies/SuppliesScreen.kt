package com.drbadr.myclinic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
    // -----------------------------------------------------------------------------
    // **القراية لازم تعيد رسم الشاشة** (عيب الدكتور ٣١/١٢ ١:٤٦: «الاستور مش بيظهر غير
    // لما اعمل إضافة نقص جديد»).
    //
    // الاستورات ودفعاتها **مش** جزء من `loadAll` — بيتقروا مرة واحدة عند فتح الشاشة
    // عشان حصة فايربيز (`FirestoreRepo.loadStores`). يعني في أول فريم القايمة فاضية
    // بحق، واللي فيها بيوصل بعد كده من الشبكة.
    //
    // والقراية كانت `local.load { }` — إمضاء فاضي: الرد بيوصل، والمستودع بيتلي، ومفيش
    // أي حالة Compose بتتغير. فالشاشة بتفضل على الفريم الأول للأبد: «0 استور» ومفيش
    // كارت استور، مع إن الأصناف ظاهرة (دي بتيجي من `loadAll`). وأول ما الدكتور يضيف
    // نقص، `newItem = false` بيعمل recomposition، فالشاشة بتقرا المستودع من جديد —
    // والاستور بيبان «بعد الإضافة». ده مش شرط في الاستور، ده كان الرسم متأخر.
    //
    // **وقراية `revision` في جسم الشاشة هي نص الإصلاح التاني** (اتقاس في رن
    // 52867056842 على api29/30/33): لما الرد كان بيسجّل حالته في كارت الأرقام بس،
    // الـlambda بتاعة الكارت هي اللي كانت بتتعاد (مجموعة restartable لوحدها)، فالشاشة
    // طلعت «2 استور» فوق و«الاستورات (0)» تحت وكله في «أصناف من غير استور» في نفس
    // الفريم. القايمة دي قايمة عادية مش observable، فاللي بيخلي الشاشة كلها تعيد
    // الرسم هو قراية العدّاد هنا — نفس قاعدة Screens.kt:234.
    val rev = state.revision
    val stores = remember(rev) { local.stores }

    var storesLoading by remember { mutableStateOf(true) }
    var storesFailed by remember { mutableStateOf(false) }
    var loadTry by remember { mutableStateOf(0) }
    LaunchedEffect(loadTry) {
        storesLoading = true
        storesFailed = false
        local.load { ok ->
            storesLoading = false
            storesFailed = !ok
            // الشاشات التانية بتقرا `revision` (الشارة والتنبيهات)، والكتابة هنا
            // بتخلّيها تشوف القراية الجديدة في نفس اللحظة.
            state.bumpRevision()
        }
    }

    var message by remember { mutableStateOf<String?>(null) }
    var newItem by remember { mutableStateOf(false) }
    var editItem by remember { mutableStateOf<Supply?>(null) }
    var deleteItem by remember { mutableStateOf<Supply?>(null) }
    var newStore by remember { mutableStateOf(false) }
    var editStore by remember { mutableStateOf<StoreDoc?>(null) }
    var deleteStore by remember { mutableStateOf<StoreDoc?>(null) }
    var payStore by remember { mutableStateOf<StoreDoc?>(null) }
    var buyStore by remember { mutableStateOf<StoreDoc?>(null) }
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
            val counts = stores.map { s -> s to local.pending(local.itemsOf(items, s.id)).size }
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

        // كارت الأرقام + التنبيه الجاي + «+ استور جديد».
        SupplyCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SupplyStat(
                    "مطلوب طلبه", pendingAll.size.toString(),
                    when {
                        // لسه بتقرا: مفيش رقم يتقال. «0 استور» وقت القراية كذب.
                        storesLoading -> "بيقرا الاستورات…"
                        storesFailed -> "الاستورات ماقريتش"
                        else -> "${stores.size} استور"
                    },
                    Modifier.weight(1f)
                )
                SupplyStat("اتطلب", orderedAll.size.toString(), "مستني يوصل", Modifier.weight(1f))
                SupplyStat(
                    "وصل", arrivedAll.size.toString(),
                    if (arrivedAll.isEmpty()) "لسه" else "تقدر تشيلهم",
                    Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { newStore = true }) { Text("+ استور جديد") }
        }

        // القراية فشلت: «مفيش استورات» و«مش قادر أقرا» مش نفس الحاجة، والفرق بينهم
        // هو اللي بيقول للدكتور يعيد المحاولة ولا لأ.
        if (storesFailed) {
            SupplyCard {
                Text(
                    "قراءة الاستورات فشلت — الشبكة أو الصلاحية. الاستورات وأرصدتها مش على الشاشة دلوقتي.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { loadTry++ }) { Text("جرّب تاني") }
            }
        }

        // كارت لكل استور.
        stores.forEach { s ->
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
                if (money) StoreMoneyBlock(local.totals(s.id))
                SupplyDivider()
                FlowRow(
                    Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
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
                    if (canPay) {
                        // «+ مصروف» — مصروف النهاردة على حساب الاستور. بيتجمع على اللي قبله،
                        // والرصيد بيرحّل بيه (طلب الدكتور ٣١/١٢ ٦:٥٠). مابيعملش مصروف في
                        // «المصروفات» عشان مايتحسبش مرتين.
                        if (canPay) OutlinedButton(onClick = { buyStore = s }) { Text("+ مصروف") }
                        OutlinedButton(onClick = { payStore = s }) { Text("+ دفعة") }
                    }
                    // «الدفعات (N)» سجل، مش دفعة جديدة — نفس زرار الصفحة (app.js:4529).
                    OutlinedButton(onClick = { logStore = s }) { Text("الدفعات (${pays.size})") }
                    if (notArrived.isNotEmpty()) {
                        OutlinedButton(onClick = { arriveAllAt = s }) { Text("الكل وصل") }
                    }
                    // «نقل الباقي للمحل التاني» (طلب الدكتور 20/12): نقل الاستور كله مرة
                    // واحدة بدل صنف صنف. الزرار بيختفي لوحده لما مايبقاش فيه حاجة تتنقل
                    // أو مايبقاش فيه استور تاني — التفاصيل في `SupplyTransferRest.kt`.
                    TransferRestButton(
                        local = local,
                        store = s,
                        items = storeItems,
                        onDone = { message = it; state.bumpRevision() }
                    )
                }
                SupplyDivider()
                // الصفوف: اللي لسه ما وصلش، **و** اللي وصل وتحت الحد الأدنى (محتاج
                // يتطلب تاني). القاعدة من `Reminders.supplyNeeded` — نفس اللي التذكير
                // والشارة والعدّاد بيقروا بيها، فالتنبيه مايجيبش اسم صنف مش على الشاشة.
                val shown = storeItems.filter {
                    SupplyState.of(it.status) != SupplyState.ARRIVED || Reminders.supplyNeeded(it)
                }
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
                    "الاستورات (${stores.size})",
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
                message = line; newStore = false; state.bumpRevision(); local.load { state.bumpRevision() }
            }
        )
    }
    editStore?.let { s ->
        StoreDialog(
            state = state, local = local, existing = s, canSetOpening = money,
            onClose = { editStore = null },
            onSaved = { line ->
                message = line; editStore = null; state.bumpRevision(); local.load { state.bumpRevision() }
            }
        )
    }

    buyStore?.let { s ->
        StoreBuyDialog(local, s, onClose = { buyStore = null })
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
        GlassAlertDialog(
            destructive = true,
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
        val other = stores.firstOrNull { it.id != s.id }
        GlassAlertDialog(
            destructive = true,
            onDismissRequest = { deleteStore = null },
            title = { Text("مسح الاستور") },
            confirmButton = {
                TextButton(onClick = {
                    // الأصناف بتمشي مع الاستور اللي فاضل بالحالة اللي هي عليها (تاريخ الإرسال
                    // مابيتفضّاش) — مسار المسح مختلف عن النقل بإرادة، زي الصفحة.
                    its.forEach { item -> local.carryOver(item, other?.id ?: "") }
                    local.deleteStore(s.id)
                    state.bumpRevision()
                    local.load { state.bumpRevision() }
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
        GlassAlertDialog(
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
        GlassAlertDialog(
            destructive = true,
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
