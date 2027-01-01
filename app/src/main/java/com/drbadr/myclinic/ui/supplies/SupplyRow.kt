package com.drbadr.myclinic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.HorizontalDivider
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
import com.drbadr.myclinic.core.Money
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
 * هيكل صف الصنف، زي `.sup-row` في الصفحة بالحرف (styles.css:763-768):
 *
 * ```
 * .sup-row  { display:grid; grid-template-columns:minmax(0,1fr) auto; gap:6px 8px }
 * .sup-acts { grid-column:1 / -1; display:flex; flex-wrap:wrap }
 * ```
 *
 * يعني: الاسم و«× الكمية» والملاحظات والحد الأدنى والتاريخ في سطرهم بعرض الكارت كله،
 * والحالة والأفعال في سطر تحته بيلتفّوا لو مالقوش مكان.
 *
 * قبل كده كانوا كلهم `Row` واحد: الحالة و«وصل» و«اتطلب» و«حوّله للتاني» وزرارين أيقونات
 * = 891px من كارت عرضه الداخلي 936px على شاشة 411dp، فالاسم كان بياخد 24px ويتكتب حرف
 * في كل سطر (api29) أو صفر وخلاص مايتكتبش خالص (api34-pixel5). قايمة مستلزمات من غير
 * اسم الصنف مش قايمة مستلزمات.
 *
 * الشكل ده كمان هو اللي بيصمد لما حجم الخط يبقى 2.0: السطر التاني بيلتف بدل ما يزق الاسم.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SupplyItemRow(
    name: String,
    sub: String,
    actions: @Composable () -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Text(
            name,
            Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            sub,
            Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(
            Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) { actions() }
    }
}

/** الـpill وسط سطر الأفعال: زر 48dp جنبه pill 28dp، والاتنين على نص السطر. */
@Composable
private fun PillInActions(state: SupplyState) {
    Box(Modifier.height(48.dp), contentAlignment = Alignment.Center) { SupplyPill(state) }
}

/** «× الكمية · الملاحظات · الحد الأدنى · اتبعت التاريخ» — نفس `.sup-id small`. */
internal fun supplyLine(item: Supply): String = buildString {
    append("× ")
    append(item.qty)
    // الملاحظة بعد الكمية زي الصفحة (`app.js:4495`: «× qty · note · اتبعت …»).
    if (item.note.isNotBlank()) append(" · ").append(item.note)
    if (item.minQty > 0) append(" · الحد الأدنى ").append(item.minQty)
    if (item.orderedAt.isNotBlank()) {
        append(" · اتبعت ")
        append(runCatching { Fmt.date(java.time.Instant.parse(item.orderedAt)) }.getOrDefault(""))
    }
}

/**
 * صنف في كارت الاستور (app.js:4492): الاسم، «× الكمية» وتحتها الملاحظات والحد الأدنى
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
    SupplyItemRow(item.name, supplyLine(item)) {
        PillInActions(state)
        if (state != SupplyState.ARRIVED) {
            TextButton(onClick = onArrive) { Text("وصل") }
        }
        // «اتطلب» بيظهر لما الصنف محتاج طلب فعلاً — مش لما حالته «مطلوب» بس.
        // صنف «وصل» وكميته تحت الحد الأدنى اللي الدكتور حدده محتاج يتطلب تاني،
        // و`Reminders.supplyNeeded` هو اللي بيقول كده للتذكير والشارة والعدّاد.
        if (com.drbadr.myclinic.core.Reminders.supplyNeeded(item)) {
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
 * صف في «وصل خلاص» (app.js:4515): الاسم، «× الكمية · الاستور»، حالته،
 * «رجّعه مطلوب» وحذف.
 */
@Composable
fun ArrivedSupplyRow(
    item: Supply,
    storeName: String,
    onBack: () -> Unit,
    onDelete: () -> Unit
) {
    SupplyItemRow(
        item.name,
        "× ${item.qty}" + if (storeName.isBlank()) "" else " · $storeName"
    ) {
        PillInActions(SupplyState.ARRIVED)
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
    SupplyItemRow(
        item.name,
        "× ${item.qty}" + if (item.note.isBlank()) "" else " · ${item.note}"
    ) {
        PillInActions(SupplyState.of(item.status))
        TextButton(onClick = onAssign) { Text("حدد استور") }
        IconButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, contentDescription = "حذف الصنف")
        }
    }
}

/**
 * «كان عليا / دفعت / يتبقى» — نفس `store-money` في الصفحة، و«دفعت زيادة» مش سالب.
 *
 * `FlowRow` مش `Row`: الخلية اللي مالقيتش مكان بتنزل سطر بدل ما تتقصّ. على كارت
 * عرضه الداخلي ~٣٣٠dp وبخط 2.0 الخلية الواحدة بتعدّي ١٤٠dp، فثلاثة + ٢٨dp فواصل
 * مابيدخلوش، وكانت التالتة — «يتبقى»، الرقم اللي بيفتح الشاشة عشانه — بتاخد الفتات
 * وتتكتب حرف في كل سطر. على خط 1.0 الشكل زي ما هو بالحرف: نفس الترتيب ونفس الفواصل.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreMoneyBlock(t: com.drbadr.myclinic.core.StoreTotals) {
    val carried = t.carried
    val paid = t.paid
    val left = t.left
    val today = t.today
    val total = t.total
    // **قياس على 768px/خط 2.0 (StoreMoneyWrapTest، صندوق 330dp):** الخلية لما تاخد
    // تلت الصندوق (200px) الرقم «1,200.00» محتاج 213px و«دفعت زيادة» 236px — يعني
    // `weight(1f)` مش كفاية، الرقم بيتقصّ. بعرض الصندوق كامل (660px) كل نص بيدخل
    // سطر واحد بفراغ كبير.
    //
    // فالشكل بيتغيّر مع مقاس الخط مش مع العرض: على 1.0 تلات خلايا جنب بعض زي ما
    // هي بالحرف، وعلى 1.5 وفوق كل خلية سطر كامل. الشرط على `fontScale` مقصود:
    // على 1.0 الأرقام نفسها بتدخل في 200px (106px و118px)، فمفيش سبب نغيّر الشكل.
    val stacked = androidx.compose.ui.platform.LocalDensity.current.fontScale >= 1.5f
    if (stacked) {
        Column(
            Modifier.fillMaxWidth().padding(top = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StoreMoneyCell("كان عليا", Fmt.money(carried), null, Modifier.fillMaxWidth())
            StoreMoneyCell("مصروف اليوم", Fmt.money(today), null, Modifier.fillMaxWidth())
            StoreMoneyCell("الإجمالي", Fmt.money(total), null, Modifier.fillMaxWidth())
            StoreMoneyCell("دفعت", Fmt.money(paid), null, Modifier.fillMaxWidth())
            StoreLeftCell(left, Modifier.fillMaxWidth())
        }
    } else {
        FlowRow(
            Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StoreMoneyCell("كان عليا", Fmt.money(carried), null)
            StoreMoneyCell("مصروف اليوم", Fmt.money(today), null)
            StoreMoneyCell("الإجمالي", Fmt.money(total), null)
            StoreMoneyCell("دفعت", Fmt.money(paid), null)
            StoreLeftCell(left)
        }
    }
}

/**
 * خلية الحساب الأخيرة: «يتبقى 500» لما عليه، و«دفعت زيادة 500» لما دفع أكتر.
 * العنوان هو اللي بيتغيّر مع الرقم — قبل كده كان العنوان «يتبقى» والرقم موجب
 * والملاحظة «دفعت زيادة»، فالخلية كانت بتقول حاجتين متضادتين في سطرين.
 */
@Composable
private fun StoreLeftCell(left: Double, modifier: Modifier = Modifier) {
    val cell = Money.storeLeftText(Money.piastersOf(left))
    StoreMoneyCell(cell.first, cell.second, null, modifier)
}

@Composable
private fun StoreMoneyCell(label: String, value: String, note: String?, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        if (note != null) {
            Text(note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** فاصل الاستور: نفس فاصل التقارير (`HorizontalDivider(color = p.line, thickness = 1.dp)`). */
@Composable
fun SupplyDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 6.dp),
        color = LocalPalette.current.line,
        thickness = 1.dp
    )
}
