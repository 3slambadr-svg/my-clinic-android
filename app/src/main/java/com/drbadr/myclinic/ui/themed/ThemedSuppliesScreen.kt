package com.drbadr.myclinic.ui.themed

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.R
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Reminders
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.DeleteStorePayDialog
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.MoveSupplyDialog
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.StoreBuyDialog
import com.drbadr.myclinic.ui.StoreDialog
import com.drbadr.myclinic.ui.StoreDoc
import com.drbadr.myclinic.ui.StoreOrderButtons
import com.drbadr.myclinic.ui.StorePay
import com.drbadr.myclinic.ui.StorePayDialog
import com.drbadr.myclinic.ui.SuppliesLocal
import com.drbadr.myclinic.ui.SupplyDivider
import com.drbadr.myclinic.ui.SupplyItemDialog
import com.drbadr.myclinic.ui.SupplyState
import com.drbadr.myclinic.ui.SupplyTemplateDialog
import com.drbadr.myclinic.ui.TransferRestButton
import com.drbadr.myclinic.ui.rememberKeptScroll
import com.drbadr.myclinic.ui.skins.CardStyle
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.Skin
import com.drbadr.myclinic.ui.skins.iconFor
import com.drbadr.myclinic.ui.skins.skinClickable

/**
 * «مستلزمات العيادة» بالشكل المثيم — نفس وظايف `SuppliesTab` بالحرف، برسم النموذج.
 *
 * الترتيب من فوق لتحت زي الشاشة الحالية: الشريط (العنوان + ترس الإعدادات + «+ نقص جديد»)
 * · تنبيه يوم الطلب · كارت الأرقام · كارت لكل استور (الاسم، رقم الواتساب، الحساب،
 * الأفعال، النواقص) · «وصل خلاص» · «أصناف من غير استور» · «دفعات استورات اتشالت» ·
 * قايمة الاستورات.
 *
 * **الوظيفة ماتغيّرتش:** كل زرار بينادي نفس دالة `SuppliesLocal` اللي الشاشة القديمة
 * بتناديها، وكل الحوارات هي هي (`SupplyItemDialog` … `DeleteStorePayDialog`).
 * **الأرقام كلها من [skin] و[LocalPalette]:** مفيش لون مكتوب هنا، ومفيش مقاس خط مخمّن —
 * كل مقاس من جدول المواصفة §1 أو من CSS النموذج.
 *
 * الأرقام المتكررة (12/14/20 جسم الشاشة، 10/14 زر، 4/8 شيبس، 11/12 كارت إحصائية) من
 * `clinic-themes-prototype.html` (§.body / .btn / .chip / .stat)، والخط بالـdp مش sp زي
 * العقد: `dp.toSp()` بيقفل تكبير خط النظام. **حشو الكارت وحوافه وحدوده وظله** مش أرقام
 * هنا: `SkinShapes.cardPadding`/`card`/`button`/`chip`/`borderWidth`، و`Skin.cardShadow`،
 * و`SkinGlass.cardTopLine`، وحد الشعر `SkinShapes.hairline`.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemedSuppliesScreen(
    state: AppState,
    skin: Skin = LocalSkin.current
) {
    val ready = state.identity as? IdentityState.Ready
    if (ready == null || !ready.can("expenses")) {
        RefusedSupplies(state, ready, skin)
        return
    }
    val p = LocalPalette.current
    val local = SuppliesLocal.of(state)
    // أرقام الفلوس ورا صلاحية «الحسابات» زي الصفحة: اللي ماسك المستلزمات ومش ماسك
    // الحسابات بيشوف الأصناف والحالات، مش الأرصدة.
    val money = ready.can("accounts")
    // الكتابة على الفلوس حاجة تانية غير عرضها — نفس قاعدة الشاشة القديمة بالحرف.
    val canPay = money
    val canDelete = money && ready.can("delete")
    val items = state.repo.supplies()
    // قراية `revision` في جسم الشاشة هي اللي بتخلي الاستورات اللي وصلت من الشبكة
    // ترسم — القايمة العادية مش observable (نفس إصلاح ٣١/١٢ في الشاشة القديمة).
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
    var deletePay by remember { mutableStateOf<StorePay?>(null) }

    val pendingAll = local.pending(items)
    val orderedAll = local.ordered(items)
    val arrivedAll = local.arrived(items)
    val orphans = local.orphans(items)
    val orphanPays = local.orphanPays()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberKeptScroll("supplies:themed"))
            .padding(
                start = skin.shapes.bodySide,
                end = skin.shapes.bodySide,
                top = skin.shapes.bodyTop,
                bottom = skin.shapes.bodyBottom
            ),
        verticalArrangement = Arrangement.spacedBy(skin.shapes.bodyGap)
    ) {
        // ---- الشريط: العنوان + ترس الإعدادات (دكتور بس) + «+ نقص جديد» ----
        Row(
            Modifier.fillMaxWidth().padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "مستلزمات العيادة",
                Modifier.weight(1f),
                style = txt(19f, FontWeight.Bold),
                color = p.text,
                maxLines = 1
            )
            if (ready.role == Role.ADMIN) {
                HeadIcon(skin, R.drawable.ic_settings, "إعدادات القسم") { templateOpen = true }
            }
            TBtn("+ نقص جديد", skin) { newItem = true }
        }

        // ---- رسالة نتيجة آخر فعل: نفس مكان الكارت في الشاشة القديمة ----
        message?.let { line ->
            NoteCard(skin, line) { message = null }
        }

        // ---- النهاردة يوم طلب؟ نفس كارت الصفحة من غير زرار ----
        if (Reminders.suppliesDayNow() && pendingAll.isNotEmpty()) {
            val counts = stores.map { s -> s to local.pending(local.itemsOf(items, s.id)).size }
                .filter { it.second > 0 }
            TCard(skin) {
                Text(
                    "النهاردة يوم طلب المستلزمات",
                    style = txt(13.5f, FontWeight.Bold),
                    color = p.text
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    if (counts.isEmpty()) "مفيش أصناف مطلوبة"
                    else "محتاج تطلب: " + counts.joinToString(" · ") { "${it.first.name} ${it.second}" },
                    style = txt(10.5f),
                    color = p.muted
                )
            }
        }

        // ---- كارت الأرقام ----
        TCard(skin) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCell(
                    "مطلوب طلبه", pendingAll.size.toString(),
                    when {
                        storesLoading -> "بيقرا الاستورات…"
                        storesFailed -> "الاستورات ماقريتش"
                        else -> "${stores.size} استور"
                    },
                    p.danger, skin, Modifier.weight(1f)
                )
                StatCell("اتطلب", orderedAll.size.toString(), "مستني يوصل", p.warn, skin, Modifier.weight(1f))
                StatCell(
                    "وصل", arrivedAll.size.toString(),
                    if (arrivedAll.isEmpty()) "لسه" else "تقدر تشيلهم",
                    p.ok, skin, Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            TGhost("+ استور جديد", skin) { newStore = true }
        }

        // ---- القراية فشلت: «مفيش استورات» و«مش قادر أقرا» مش نفس الحاجة ----
        if (storesFailed) {
            TCard(skin) {
                Text(
                    "قراءة الاستورات فشلت — الشبكة أو الصلاحية. الاستورات وأرصدتها مش على الشاشة دلوقتي.",
                    style = txt(12f),
                    color = p.text
                )
                Spacer(Modifier.height(10.dp))
                TGhost("جرّب تاني", skin) { loadTry++ }
            }
        }

        // ---- كارت لكل استور ----
        stores.forEach { s ->
            val storeItems = local.itemsOf(items, s.id)
            val notArrived = storeItems.filter { SupplyState.of(it.status) != SupplyState.ARRIVED }
            val need = local.pending(storeItems)
            val pays = local.paysOf(s.id)
            val shown = storeItems.filter {
                SupplyState.of(it.status) != SupplyState.ARRIVED || Reminders.supplyNeeded(it)
            }
            TCard(skin) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        s.name,
                        Modifier.weight(1f),
                        style = txt(13.5f, FontWeight.Bold),
                        color = p.text,
                        maxLines = 1
                    )
                    RowIcon(skin, R.drawable.ic_edit, "تعديل الاستور", p.muted) { editStore = s }
                    if (canDelete) {
                        RowIcon(skin, R.drawable.ic_trash, "مسح الاستور", p.danger) { deleteStore = s }
                    }
                }
                if (s.whatsapp.isNotBlank()) {
                    androidx.compose.runtime.CompositionLocalProvider(
                        LocalLayoutDirection provides LayoutDirection.Ltr
                    ) {
                        Text(s.whatsapp, style = txt(11f), color = p.muted)
                    }
                }
                if (money) StoreMoney(local.totals(s.id))
                SupplyDivider()
                FlowRow(
                    Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (need.isNotEmpty()) {
                        // الرسالة والتحويل لمنطقهم الموجود — مفيش نسخة تانية من المنطق هنا.
                        StoreOrderButtons(
                            local = local,
                            store = s,
                            items = need,
                            onDone = { message = it; state.bumpRevision() }
                        )
                    } else {
                        Text(
                            "مفيش أصناف مطلوبة",
                            style = txt(11f),
                            color = p.muted
                        )
                    }
                    if (canPay) {
                        TGhost("+ مصروف", skin) { buyStore = s }
                        TGhost("+ دفعة", skin) { payStore = s }
                    }
                    TGhost("الدفعات (${pays.size})", skin) { logStore = s }
                    if (notArrived.isNotEmpty()) {
                        TGhost("الكل وصل", skin) { arriveAllAt = s }
                    }
                    TransferRestButton(
                        local = local,
                        store = s,
                        items = storeItems,
                        onDone = { message = it; state.bumpRevision() }
                    )
                }
                SupplyDivider()
                if (shown.isEmpty()) {
                    Text(
                        "مفيش نواقص للاستور ده.",
                        Modifier.padding(top = 6.dp),
                        style = txt(11f),
                        color = p.muted
                    )
                } else {
                    shown.forEachIndexed { i, item ->
                        if (i > 0) SupplyDivider()
                        SupplyItem(item, skin) {
                            // نفس قواعد الظهور اللي في `SupplyRow`: «وصل» و«حوّله»
                            // لللي لسه ماوصلش، و«اتطلب» للي `Reminders.supplyNeeded`
                            // شايفه محتاج طلب (وصل وتحت الحد الأدنى كمان).
                            val st = SupplyState.of(item.status)
                            TChip(st.label, chipTone(st, p), skin)
                            if (st != SupplyState.ARRIVED) {
                                TLink("وصل", skin) {
                                    local.arrive(item)
                                    state.bumpRevision()
                                    message = "اتسجل إنه وصل — ${item.name}"
                                }
                            }
                            if (Reminders.supplyNeeded(item)) {
                                TLink("اتطلب", skin) {
                                    local.request(item)
                                    state.bumpRevision()
                                    message = "اتسجل «اتطلب» — ${item.name}"
                                }
                            }
                            if (st != SupplyState.ARRIVED) {
                                TLink("حوّله للتاني", skin) { moveItem = item }
                            }
                            RowIcon(skin, R.drawable.ic_edit, "تعديل الصنف", p.muted) { editItem = item }
                            RowIcon(skin, R.drawable.ic_trash, "حذف الصنف", p.danger) { deleteItem = item }
                        }
                    }
                }
            }
        }

        // ---- «وصل خلاص» ----
        if (arrivedAll.isNotEmpty()) {
            TCard(skin) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "وصل خلاص (${arrivedAll.size})",
                        Modifier.weight(1f),
                        style = txt(13.5f, FontWeight.Bold),
                        color = p.text
                    )
                    TGhost("شيل اللي وصل", skin) { clearArrived = true }
                }
                SupplyDivider()
                arrivedAll.forEachIndexed { i, item ->
                    if (i > 0) SupplyDivider()
                    SupplyItem(
                        item,
                        skin,
                        sub = "× ${item.qty}" + local.storeName(item.storeId).let {
                            if (it.isBlank()) "" else " · $it"
                        }
                    ) {
                        TChip(SupplyState.ARRIVED.label, chipTone(SupplyState.ARRIVED, p), skin)
                        TLink("رجّعه مطلوب", skin) {
                            local.back(item)
                            state.bumpRevision()
                            message = "رجّعته مطلوب — ${item.name}"
                        }
                        RowIcon(skin, R.drawable.ic_trash, "حذف الصنف", p.danger) { deleteItem = item }
                    }
                }
            }
        }

        // ---- أصناف من غير استور ----
        if (orphans.isNotEmpty()) {
            TCard(skin) {
                Text(
                    "أصناف من غير استور (${orphans.size})",
                    style = txt(13.5f, FontWeight.Bold),
                    color = p.text
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "دي أصناف كان استورها اتشال — محفوظة زي ما هي، اختار لها استور عشان تدخل في رسالة الطلب.",
                    style = txt(10.5f),
                    color = p.muted
                )
                SupplyDivider()
                orphans.forEachIndexed { i, item ->
                    if (i > 0) SupplyDivider()
                    SupplyItem(
                        item,
                        skin,
                        sub = "× ${item.qty}" + if (item.note.isBlank()) "" else " · ${item.note}"
                    ) {
                        TChip(SupplyState.of(item.status).label, chipTone(SupplyState.of(item.status), p), skin)
                        TLink("حدد استور", skin) { moveItem = item }
                        RowIcon(skin, R.drawable.ic_trash, "حذف الصنف", p.danger) { deleteItem = item }
                    }
                }
            }
        }

        // ---- دفعات استورات اتشالت ----
        if (orphanPays.isNotEmpty()) {
            TCard(skin) {
                Text(
                    "دفعات استورات اتشالت (${orphanPays.size})",
                    style = txt(13.5f, FontWeight.Bold),
                    color = p.text
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "الاستور بتاعها اتشال، والدفعات لسه محسوبة في المصروفات. " +
                        "دي كلها هنا عشان تقدر تشوفها وتشيل اللي مش صح.",
                    style = txt(10.5f),
                    color = p.muted
                )
                SupplyDivider()
                orphanPays.forEach { pay ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            Fmt.date(pay.at) + " · " +
                                (if (money) Fmt.money(pay.amount) else "دفعة") + " · استور مش موجود",
                            Modifier.weight(1f),
                            style = txt(11.5f),
                            color = p.text
                        )
                        if (canDelete) {
                            RowIcon(skin, R.drawable.ic_trash, "مسح الدفعة", p.danger) { deletePay = pay }
                        }
                    }
                }
            }
        }

        // ---- قايمة الاستورات ----
        TCard(skin) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "الاستورات (${stores.size})",
                    Modifier.weight(1f),
                    style = txt(13.5f, FontWeight.Bold),
                    color = p.text
                )
                TGhost("+ استور جديد", skin) { newStore = true }
            }
        }
    }

    // ---------------------------------------------------------------------------
    // الحوارات: هي هي بالحرف — نفس الملفات ونفس الـcallbacks.
    // ---------------------------------------------------------------------------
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
        StorePayDialog(
            local, s, money, canPay = canPay, canDelete = canDelete,
            onClose = { logStore = null }, logOnly = true
        )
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
            onDismissRequest = { deleteStore = null },
            title = { Text("مسح الاستور") },
            confirmButton = {
                TextButton(onClick = {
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
                    message = if (list.size == 1) "صنف واحد اتسجل واصل"
                    else "${Ar.items(list.size)} اتسجلوا واصلين"
                    arriveAllAt = null
                }) { Text("أيوه") }
            },
            dismissButton = { TextButton(onClick = { arriveAllAt = null }) { Text("إلغاء") } }
        )
    }
    if (clearArrived) {
        GlassAlertDialog(
            onDismissRequest = { clearArrived = false },
            title = { Text("شيل اللي وصل") },
            text = {
                Text(
                    if (arrivedAll.size == 1) "تشيل صنف واحد وصل من القايمة؟"
                    else "تشيل ${Ar.items(arrivedAll.size)} وصلوا من القايمة؟"
                )
            },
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
    deletePay?.let { pay ->
        DeleteStorePayDialog(
            pay = pay,
            onCancel = { deletePay = null },
            onConfirm = {
                val r = runCatching { local.deletePay(pay.id) }.getOrNull()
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

// -----------------------------------------------------------------------------
// الرسم: كل حاجة من توكنز الثيم. مفيش لون ولا مقاس مكتوب بالإيد.
// -----------------------------------------------------------------------------

/** خط بمقاسه بالـdp: `dp.toSp()` بيلغي تكبير خط النظام، والمقاسات زي النموذج بالبكسل. */
@Composable
private fun txt(sizeDp: Float, weight: FontWeight = FontWeight.Normal): TextStyle {
    val sp = with(LocalDensity.current) { sizeDp.dp.toSp() }
    return MaterialTheme.typography.bodyLarge.copy(fontSize = sp, fontWeight = weight)
}

/** حد الكارت في الثيم: `hairline` بتاعه، وإلا خط اللوحة. */
@Composable
private fun hairOf(skin: Skin): Color {
    val p = LocalPalette.current
    val sh = skin.shapes
    val dark = p.bg.luminance() < 0.35f
    return (if (dark) sh.hairlineDark else sh.hairline) ?: p.line
}

/**
 * الكارت: نفس `.card` في النموذج — حشو `SkinShapes.cardPadding`، نصف قطر `card`،
 * حد `hairline`، ومادة `Skin.cardStyle` (زجاج بظل ناعم / مسطح بلا ظل / صلب بإزاحة).
 */
@Composable
private fun TCard(
    skin: Skin,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalPalette.current
    val sh = skin.shapes
    val hair = hairOf(skin)
    val shape = RoundedCornerShape(sh.card)
    val hard = skin.cardStyle == CardStyle.HARD
    // سطح الكارت: الستة سطح صريح (`cardFillAlpha` = ١)، والأساسي ٠٫٣٠ في الليل
    // زي كروت التطبيق الحالية.
    val dark = p.bg.luminance() < 0.35f
    val surface = if (dark) p.surface.copy(alpha = skin.cardFillAlpha) else p.surface
    // **الظل من الثيم** (`Skin.cardShadow`): ارتفاعه ولونه، مش جدول هنا.
    // `null` (هادي) = مفيش ظل · `CardStyle.HARD` (جريء) = ظل صلب بإزاحة بدون تمويه.
    val shadowSpec = skin.cardShadow
    Column(
        Modifier
            .fillMaxWidth()
            .then(
                if (shadowSpec == null) Modifier
                else if (hard) Modifier.drawBehind {
                    val off = shadowSpec.dp.dp.toPx()
                    drawRoundRect(
                        color = shadowSpec.color,
                        topLeft = Offset(off, off),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(sh.card.toPx(), sh.card.toPx())
                    )
                }
                else Modifier.shadow(
                    elevation = shadowSpec.dp.dp,
                    shape = shape,
                    clip = false,
                    ambientColor = shadowSpec.color,
                    spotColor = shadowSpec.color
                )
            )
            .clip(shape)
            .background(surface)
            .skinTopLine(skin)
            .border(sh.borderWidth, hair, shape)
            .padding(sh.cardPadding)
    ) { content() }
}

/**
 * خط الإضاءة الثابت فوق الكارت (`SkinGlass.cardTopLine`).
 *
 * النموذج بيرسمه `inset 0 1px 0` — سطر واحد رفيع على الحرف العلوي، مش لمعة بتتحرك.
 * `null` = مفيش خط، وده حال خمسة ثيمات.
 */
private fun Modifier.skinTopLine(skin: Skin): Modifier {
    val ink = skin.glass.cardTopLine ?: return this
    return drawBehind {
        drawLine(
            color = ink,
            start = Offset(0f, 0.5.dp.toPx()),
            end = Offset(size.width, 0.5.dp.toPx()),
            strokeWidth = 1.dp.toPx()
        )
    }
}

/** كارت الرسالة: نفس التوست، بس في مكان الكارت اللي فوق في الشاشة القديمة. */
@Composable
private fun NoteCard(skin: Skin, line: String, onDismiss: () -> Unit) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(skin.shapes.chip)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(lerp(p.surface, p.primary, 0.12f))
            .border(skin.shapes.borderWidth, lerp(p.surface, p.primary, 0.30f), shape)
            .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(line, Modifier.weight(1f), style = txt(11.5f), color = p.text)
        TLink("تمام", skin, onClick = onDismiss)
    }
}

/** أيقونة الشريط: 34×34 دايرة بحد الكارت وخلفية السطح — نفس `.screen-head .icon-btn`. */
@Composable
private fun HeadIcon(skin: Skin, icon: Int, label: String, onClick: () -> Unit) {
    val p = LocalPalette.current
    Box(
        Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(p.surface)
            .border(skin.shapes.borderWidth, hairOf(skin), CircleShape)
            .skinClickable(motion = skin.motion, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(iconFor(icon, skin.icons.set)),
            contentDescription = label,
            tint = p.text,
            modifier = Modifier.size(20.dp)
        )
    }
}

/** أيقونة صف: ٣٤ عرض، بلا خلفية، وحبر `ink-2` زي `.icon-btn`. */
@Composable
private fun RowIcon(skin: Skin, icon: Int, label: String, tint: Color, onClick: () -> Unit) {
    Box(
        Modifier
            .size(34.dp)
            .clip(CircleShape)
            .skinClickable(motion = skin.motion, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(iconFor(icon, skin.icons.set)),
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(skin.icons.sizeDp.dp)
        )
    }
}

/**
 * الزرار الأساسي: `.btn` — حشو 10/14، نصف قطر الزر.
 *
 * التعبئة والحبر والحد والظل من `Skin.button` (`--accent` + `--accent-ink` +
 * `--btn-border` + `--btn-shadow`). `null` = لون التطبيق الحالي (`p.primary`/`p.onFill`).
 */
@Composable
private fun TBtn(text: String, skin: Skin, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    val btn = skin.button
    val shape = RoundedCornerShape(skin.shapes.button)
    Button(
        onClick = onClick,
        // ظل الزرار من الثيم بره القص (Material Button بيرسم سطحه بنفسه).
        modifier = modifier.then(
            if (btn != null && btn.shadow != null) Modifier.shadow(
                elevation = 8.dp,
                shape = shape,
                clip = false,
                ambientColor = btn.shadow,
                spotColor = btn.shadow
            ) else Modifier
        ),
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = btn?.bg ?: p.primary,
            contentColor = btn?.ink ?: p.onFill
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp,
            disabledElevation = 0.dp
        ),
        border = btn?.border?.let { BorderStroke(skin.shapes.borderWidth, it) },
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(text, style = txt(12.5f, FontWeight.Bold), maxLines = 1)
    }
}

/** الزرار الشفاف: نفس `.btn-ghost` — تعبئة أكسنت ١٢٪ وحد ٣٠٪. */
@Composable
private fun TGhost(text: String, skin: Skin, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    // **الزرار الشبح من الثيم** (`Skin.ghostButton` = `.btn-ghost`) — كان حساب من البالِت.
    val gb = skin.ghostButton
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(skin.shapes.button),
        border = BorderStroke(skin.shapes.borderWidth, gb?.border ?: p.primary.copy(alpha = 0.30f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = gb?.bg ?: p.primary.copy(alpha = 0.12f),
            contentColor = gb?.ink ?: p.primary
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(text, style = txt(11.5f, FontWeight.Bold), maxLines = 1)
    }
}

/** فعل نصي زي `.link`: بلا خلفية، حبر الأكسنت، ١١/٧٠٠. */
@Composable
// `onClick` آخر برامتر: النداءات بتستخدم trailing lambda (`TLink("وصل", skin) { … }`)،
// وطول ما `tone` بعدها الكومبايلر بيحط اللامدا في `tone` ويرمي
// «No value passed for parameter onClick».
private fun TLink(text: String, skin: Skin, tone: Color? = null, onClick: () -> Unit) {
    val p = LocalPalette.current
    Text(
        text,
        Modifier
            .clip(RoundedCornerShape(skin.shapes.chip))
            .skinClickable(motion = skin.motion, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        style = txt(11f, FontWeight.Bold),
        color = tone ?: p.primary,
        maxLines = 1
    )
}

/** الشيبس: نفس `.chip` — حشو 4/8، ١٠/٧٠٠، تعبئة ١٦٪ وحد ٣٥٪ وحبر ٨٥٪. */
@Composable
private fun TChip(text: String, tone: Color, skin: Skin) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(skin.shapes.chip)
    Box(
        Modifier
            .clip(shape)
            .background(tone.copy(alpha = 0.16f))
            .border(skin.shapes.borderWidth, tone.copy(alpha = 0.35f), shape)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text, style = txt(10f, FontWeight.Bold), color = lerp(tone, p.text, 0.15f), maxLines = 1)
    }
}

/** لون الحالة الواحدة — نفس `SupplyPill`: مستحق/انتظار/نجاح. */
private fun chipTone(state: SupplyState, p: com.drbadr.myclinic.ui.Palette): Color = when (state) {
    SupplyState.NEED -> p.danger
    SupplyState.ORDERED -> p.warn
    SupplyState.ARRIVED -> p.ok
}

/** خلية إحصائية: نفس `.stat` — حشو 11/12، عنوان ١٠٫٥، رقم ١٩/٧٠٠، تعليق ١٠. */
@Composable
private fun StatCell(
    label: String,
    value: String,
    note: String,
    tone: Color,
    skin: Skin,
    modifier: Modifier = Modifier
) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(skin.shapes.card)
    Column(
        modifier
            .clip(shape)
            .background(lerp(p.surface, tone, 0.14f))
            .border(skin.shapes.borderWidth, lerp(p.line, tone, 0.45f), shape)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(label, style = txt(10.5f), color = p.muted, maxLines = 1)
        Text(value, style = txt(19f, FontWeight.Bold), color = lerp(tone, p.text, 0.22f), maxLines = 1)
        Text(note, style = txt(10f), color = p.muted, maxLines = 2)
    }
}

/**
 * حساب الاستور: «كان عليا / مصروف اليوم / الإجمالي / دفعت / يتبقى» — نفس الأرقام
 * اللي `local.totals` بيرجّعها، و«دفعت زيادة» من `Money.storeLeftText` نفسه.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StoreMoney(t: com.drbadr.myclinic.core.StoreTotals) {
    val p = LocalPalette.current
    val left = Money.storeLeftText(Money.piastersOf(t.left))
    FlowRow(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        MoneyCell("كان عليا", Fmt.money(t.carried), p, p.text)
        MoneyCell("مصروف اليوم", Fmt.money(t.today), p, p.text)
        MoneyCell("الإجمالي", Fmt.money(t.total), p, p.text)
        MoneyCell("دفعت", Fmt.money(t.paid), p, p.text)
        MoneyCell(left.first, left.second, p, if (t.left > 0.0) p.danger else p.ok)
    }
}

@Composable
private fun MoneyCell(label: String, value: String, p: com.drbadr.myclinic.ui.Palette, ink: Color) {
    Column {
        Text(label, style = txt(10f), color = p.muted, maxLines = 1)
        Text(value, style = txt(14f, FontWeight.Bold), color = ink, maxLines = 1)
    }
}

/**
 * صف صنف: الاسم ١٣/٧٠٠، وتحته سطر الكمية والملاحظات، وتحته الشيبس والأفعال.
 * نفس ترتيب `SupplyRow` — الاسم لوحده في سطره عشان مايتقصّش على أي عرض.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SupplyItem(
    item: Supply,
    skin: Skin,
    sub: String = supplySub(item),
    actions: @Composable () -> Unit
) {
    val p = LocalPalette.current
    Column(
        Modifier.fillMaxWidth().padding(vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(item.name, style = txt(13f, FontWeight.Bold), color = p.text)
        Text(sub, style = txt(10.5f), color = p.muted)
        FlowRow(
            Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) { actions() }
    }
}

/** «× الكمية · الملاحظات · الحد الأدنى · اتبعت التاريخ» — نفس سطر الشاشة القديمة. */
private fun supplySub(item: Supply): String = buildString {
    append("× ")
    append(item.qty)
    if (item.note.isNotBlank()) append(" · ").append(item.note)
    if (item.minQty > 0) append(" · الحد الأدنى ").append(item.minQty)
    if (item.orderedAt.isNotBlank()) {
        append(" · اتبعت ")
        append(runCatching { Fmt.date(java.time.Instant.parse(item.orderedAt)) }.getOrDefault(""))
    }
}

/** شاشة الرفض: نفس السبب ونفس الأفعال، برسم الثيم. */
@Composable
private fun RefusedSupplies(state: AppState, ready: IdentityState.Ready?, skin: Skin) {
    val p = LocalPalette.current
    Column(
        Modifier.fillMaxSize().padding(
            start = skin.shapes.bodySide,
            end = skin.shapes.bodySide,
            top = skin.shapes.bodyTop,
            bottom = skin.shapes.bodyBottom
        ),
        verticalArrangement = Arrangement.spacedBy(skin.shapes.bodyGap)
    ) {
        Text("مستلزمات العيادة", style = txt(19f, FontWeight.Bold), color = p.text)
        TCard(skin) {
            Text(
                "الحساب ده مش مسموح له بالمصروفات ومستلزمات العيادة. " +
                    "الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات.",
                style = txt(13f),
                color = p.text
            )
            Spacer(Modifier.height(12.dp))
            if (ready != null && ready.role == Role.ADMIN) {
                TBtn("افتح الإعدادات ← المستخدمين", skin) { state.open(Route.Settings) }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TBtn("روح للرئيسية", skin) { state.open(Route.Home) }
                    TGhost("اطلب من الدكتور يفعّلها", skin) { state.open(Route.Settings) }
                }
            }
        }
    }
}
