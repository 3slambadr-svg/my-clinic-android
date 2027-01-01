package com.drbadr.myclinic.ui.themed

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drbadr.myclinic.core.AccountRow
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.couldNotRead
import com.drbadr.myclinic.core.isReady
import com.drbadr.myclinic.core.loadError
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ClinicCard
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.MoneyRefusal
import com.drbadr.myclinic.ui.Palette
import com.drbadr.myclinic.ui.PaymentDialog
import com.drbadr.myclinic.ui.PaymentWriteLine
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.openClinicWhatsApp
import com.drbadr.myclinic.ui.rememberKeptScroll
import com.drbadr.myclinic.ui.rememberToday
import com.drbadr.myclinic.ui.reminderText
import com.drbadr.myclinic.ui.screenBottomInset
import com.drbadr.myclinic.ui.skins.CardStyle
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.Skin
import com.drbadr.myclinic.ui.skins.SkinButton
import com.drbadr.myclinic.ui.skins.SkinShadow
import com.drbadr.myclinic.ui.skins.skinClickable

/**
 * شاشة «الحسابات» بشكل النموذج (`clinic-themes-prototype.html`) — ملف جديد، ومفيش أي
 * تعديل في `AccountsScreen.kt` ولا `Shell.kt` ولا `Skin.kt`.
 *
 * **الوظيفة زي ما هي بالحرف:** نفس الـstate، ونفس الـcallbacks، ونفس الحوارات
 * (`PaymentDialog` وحوار حذف الدفعة)، ونفس حساب الأرقام من `Money` و`AccountRow`.
 * اللي اتغيّر هو الرسم بس: كارت/شيبس/زر/صف فاتورة بمقاسات المواصفة (`theme-design-spec.md`).
 *
 * **من فين كل رقم:**
 * - الحواف والحشو وسُمك الحد والظل وخط الإضاءة: من `Skin` (`shapes.card/chip/button/borderWidth`
 *   · `cardStyle` · `cardShadow` · `glass.cardTopLine`) — `ClinicCard` هو اللي بيرسم
 *   كروت الشاشة، فمفيش نسخة تانية من منطق الكارت هنا. الصفوف (`InvoiceRow`) وكروت
 *   الأرقام (`StatTile`) بيتـرسموا هنا، فبـياخدوا نفس التوكنز بنفس الترتيب اللي في
 *   الرئيسية المتثيمة (`themed/HomeScreen`).
 * - الألوان: من `Palette` بس. مفيش `Color(0x…)` في الملف خالص؛ خلطات النموذج
 *   (`color-mix`) بتتحسب هنا بـ`copy(alpha)` و`lerp` — نفس معنى الخلطة بالظبط.
 * - مقاسات الخط: أرقام المواصفة بالـpx. في أندرويد اتحوّلت لـ`sp` مع قفل `fontScale`
 *   على 1.0 جوه الشاشة (المواصفة §0 و§7.10: dp للخط عشان تكبير النظام ما يكسرش الكروت).
 * - الحشو/المسافة: جسم الشاشة من `shapes.bodyTop/bodySide/bodyBottom/bodyGap` —
 *   12/14/20 ومسافة 12، و«هادي» 16/16/22 ومسافة 16.
 *
 * **فروق مقروءة من الـCSS مباشرة (مش من الدماغ):** `.t-gold[data-mode=dark] .chip-ok`
 * و`.chip-wait` (شفاف بحد ذهبي — بند مفتوح، مفيش توكن)، `.t-neon .invoice` (سطح
 * ممزوج 8٪ أكسنت — بند مفتوح، الشاشة على `p.surface` زي الرئيسية)،
 * `.t-brutal .btn-ghost` (أبيض بحد 2px وظل صلب)، `.t-minimal` (مفيش ظل)،
 * `.t-brutal .chip` (حد 2px = `shapes.borderWidth` أصلاً).
 */
@Composable
fun ThemedAccountsScreen(
    state: AppState,
    skin: Skin = LocalSkin.current,
    todayMode: Boolean = false
) {
    // مسار الرفض واحد زي الشاشة الحالية: نفس الدالة ونفس النص (SPEC 3.2).
    if (!state.identity.can("accounts")) {
        MoneyRefusal(state, "الحسابات والمديونيات")
        return
    }
    val density = LocalDensity.current
    // مقاس خط النظام **قبل** القفل: عليه بيتقرر هل التلات أرقام يفضلوا في صف واحد.
    val systemFontScale = density.fontScale
    val widthDp = LocalConfiguration.current.screenWidthDp
    val dark = LocalPalette.current.bg.luminance() < 0.35f
    val p = if (dark) skin.dark else skin.light
    val look = remember(skin, dark) { Look(skin, p, dark) }
    CompositionLocalProvider(LocalDensity provides Density(density.density, 1f)) {
        AccountsBody(
            state = state,
            look = look,
            todayMode = todayMode,
            // نفس قاعدة الشاشة الحالية (fontScale ≥ 1.4) وزوّدنا العرض: تحت 360dp
            // تلات كروت جنب بعض بتضيّق الشرح لـ2.8 سطر (تعليق `AccountsScreen`).
            stacked = systemFontScale >= 1.4f || widthDp < 360
        )
    }
}

/** فلتر «كل الأرصدة» — نفس الأربعة ونفس الترتيب. */
private enum class Filter(val label: String) {
    ALL("الكل"),
    OVERDUE("متأخرين"),
    FOLLOW_UP("في المتابعة"),
    CREDIT("لهم رصيد")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccountsBody(state: AppState, look: Look, todayMode: Boolean, stacked: Boolean) {
    val money = Money(state.repo)
    val today = rememberToday()
    val context = LocalContext.current
    var filter by remember { mutableStateOf(Filter.ALL) }
    var payingFor by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableStateOf(0) }
    var allToday by remember { mutableStateOf(false) }
    var deleteToday by remember { mutableStateOf<String?>(null) }

    val ready = state.repo.isReady()
    val failed = state.repo.loadError()
    val couldNotRead = state.repo.couldNotRead()
    // **كل الأرقام من الملخص الواحد** (٢/١): `rows(today)` كانت بتلف على كل مريض وكل
    // حركة لكل واحد جوه الرسمة، و`totalDebt` و`debtInFollowUp` بيعيدوا نفس اللفة كلها.
    val summary = state.moneySummary
    val rows = remember(summary, ready) { if (ready) summary?.rows ?: emptyList() else emptyList() }
    val debts = remember(rows) { rows.filter { it.debt > 0L } }
    val overdue = remember(rows) { rows.filter { it.debt > 0L && it.overdueDays >= money.overdueThreshold() } }
    val inFollowUp = summary?.debtInFollowUp ?: 0L
    val totalDebtText = summary?.let { amountPart(money, it.totalDebt) } ?: "…"
    val todayCollectedText = summary?.let { amountPart(money, it.today.collected) } ?: "…"
    val todayPaymentsText = summary?.let { Ar.payments(it.today.payments) } ?: "…"
    val todaysPayments = remember(state.revision, refresh) {
        state.repo.patients()
            .flatMap { patient -> state.repo.paymentsOf(patient.id).map { patient to it } }
            .filter { (_, pay) -> Fmt.date(pay.at) == Fmt.date(today) }
            .sortedByDescending { (_, pay) -> pay.at }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberKeptScroll("themed-accounts:1"))
            .screenBottomInset()
            .padding(top = look.skin.shapes.bodyTop, bottom = look.skin.shapes.bodyBottom)
    ) {
        // ---- رسالة التأكيد اللي بتظهر بعد الحفظ أو الحذف
        val msg = message
        if (msg != null) {
            ClinicCard(color = look.p.accentWeak, borderColor = look.p.accentLine) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        msg,
                        fontSize = T.body,
                        color = look.p.text,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.size(8.dp))
                    ThemedButton("تمام", look, AccBtnKind.GHOST, onClick = { message = null })
                }
            }
        }

        // ---- «+ تسجيل دفعة» فوق، زي التطبيق القديم (زر واحد أساسي في الشاشة)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = look.side, vertical = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            ThemedButton("+ تسجيل دفعة", look, AccBtnKind.PRIMARY, onClick = { payingFor = "" })
        }

        // ---- مدفوعات النهاردة
        if (todayMode) {
            ClinicCard {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("مدفوعات النهاردة", fontSize = T.title, fontWeight = FontWeight.Bold, color = look.p.text)
                    if (todaysPayments.size > 3) {
                        ThemedButton(
                            if (allToday) "اعرض أقل" else "عرض الكل",
                            look,
                            AccBtnKind.MINI_GHOST,
                            onClick = { allToday = !allToday }
                        )
                    }
                }
                Spacer(Modifier.height(9.dp))
                when {
                    (!ready && failed != null) || couldNotRead -> {
                        MutedText("ما اتحمّلتش من السحابة.", look)
                        Spacer(Modifier.height(6.dp))
                        ThemedButton("جرّب تاني", look, AccBtnKind.GHOST, onClick = { refresh++ })
                    }
                    !ready -> MutedText("بيتم التحميل…", look)
                    todaysPayments.isEmpty() -> MutedText("مفيش مدفوعات النهاردة.", look)
                    else -> {
                        val shown = if (allToday) todaysPayments else todaysPayments.take(3)
                        shown.forEachIndexed { index, (patient, pay) ->
                            if (index > 0) Hairline(look)
                            PaymentRow(state, look, money, patient.name, pay, onDelete = { deleteToday = pay.id }, onRetry = { state.bumpRevision(); refresh++ })
                        }
                        Spacer(Modifier.height(8.dp))
                        Hairline(look)
                        Spacer(Modifier.height(9.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("إجمالي النهاردة:", fontSize = T.title, fontWeight = FontWeight.Bold, color = look.p.text)
                            Amount(look, summary?.let { money.text(it.today.collected) } ?: "…", T.moneyBig, look.p.accent)
                        }
                    }
                }
            }
        }

        // ---- التلات أرقام: المديونيات · المتأخرين · المحصل النهاردة
        if (ready) {
            val debtHint = Ar.debtors(debts.size) +
                (if (inFollowUp > 0L) " · ${money.text(inFollowUp)} في المتابعة" else "")
            if (stacked) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = look.side, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatTile(
                        look,
                        label = "إجمالي المديونيات",
                        value = totalDebtText,
                        unit = " ج.م",
                        hint = debtHint,
                        tint = look.p.dangerWeak,
                        ink = look.p.danger,
                        line = look.p.danger.copy(alpha = 0.42f),
                        modifier = Modifier.fillMaxWidth()
                    )
                    StatTile(
                        look,
                        label = "متأخرين ${Ar.days(money.overdueThreshold().toInt())}+",
                        value = overdue.size.toString(),
                        unit = null,
                        hint = if (overdue.isEmpty()) "" else "${overdue.size} محتاجين تنبيه",
                        tint = look.p.warnWeak,
                        ink = look.p.warn,
                        line = look.p.warn.copy(alpha = 0.42f),
                        modifier = Modifier.fillMaxWidth()
                    )
                    StatTile(
                        look,
                        label = "المحصل النهاردة",
                        value = todayCollectedText,
                        unit = " ج.م",
                        hint = todayPaymentsText,
                        tint = look.p.okWeak,
                        ink = look.p.ok,
                        line = look.p.ok.copy(alpha = 0.42f),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = look.side, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        look,
                        label = "إجمالي المديونيات",
                        value = totalDebtText,
                        unit = " ج.م",
                        hint = debtHint,
                        tint = look.p.dangerWeak,
                        ink = look.p.danger,
                        line = look.p.danger.copy(alpha = 0.42f),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        look,
                        label = "متأخرين ${Ar.days(money.overdueThreshold().toInt())}+",
                        value = overdue.size.toString(),
                        unit = null,
                        hint = if (overdue.isEmpty()) "" else "${overdue.size} محتاجين تنبيه",
                        tint = look.p.warnWeak,
                        ink = look.p.warn,
                        line = look.p.warn.copy(alpha = 0.42f),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        look,
                        label = "المحصل النهاردة",
                        value = todayCollectedText,
                        unit = " ج.م",
                        hint = todayPaymentsText,
                        tint = look.p.okWeak,
                        ink = look.p.ok,
                        line = look.p.ok.copy(alpha = 0.42f),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            ClinicCard { MutedText("بيتم التحميل…", look) }
        }

        // ---- تنبيه المتأخرين
        if (ready && overdue.isNotEmpty()) {
            ClinicCard(color = look.p.dangerWeak, borderColor = look.p.danger) {
                Text("تنبيه المتأخرين", fontSize = T.title, fontWeight = FontWeight.Bold, color = look.p.danger)
                Spacer(Modifier.height(8.dp))
                overdue.forEachIndexed { index, row ->
                    if (index > 0) Hairline(look)
                    OverdueRow(
                        look = look,
                        money = money,
                        row = row,
                        onPay = { payingFor = row.patient.id },
                        onWhatsApp = {
                            val text = reminderText(row.patient.name, money.text(row.balance))
                            message = if (openClinicWhatsApp(context, row.patient.phone, text)) {
                                "فتحنا واتساب بيزنس العيادة على شات ${row.patient.name}"
                            } else {
                                "واتساب بيزنس مش متسطب — مفيش رسالة اتبعتت"
                            }
                        }
                    )
                }
            }
        }

        // ---- الفلاتر (شيبس)
        if (todayMode) {
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = look.side, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Filter.entries.forEach { f ->
                    ThemedChip(f.label, look, selected = f == filter, onClick = { filter = f })
                }
            }
        }

        val shown = when (filter) {
            Filter.ALL -> rows.filter { it.hasActivity && it.balance != 0L }
                .sortedWith(compareByDescending<AccountRow> { it.balance })
            Filter.OVERDUE -> overdue
            Filter.FOLLOW_UP -> rows.filter { it.openFollowUp }
                .sortedWith(compareByDescending<AccountRow> { it.balance })
            Filter.CREDIT -> rows.filter { it.balance < 0L }
                .sortedWith(compareBy<AccountRow> { it.balance })
        }

        // ---- «كل الأرصدة»: عنوان، وبعده صف فاتورة لكل رصيد (زي `.invoices` في النموذج)
        Text(
            "كل الأرصدة",
            fontSize = T.title,
            fontWeight = FontWeight.Bold,
            color = look.p.text,
            modifier = Modifier.padding(start = look.side, end = look.side, top = 14.dp, bottom = 8.dp)
        )
        if (!ready || couldNotRead) {
            InvoiceRow(look) {
                MutedText(
                    when {
                        failed != null -> "الأرصدة ما اتحمّلتش من السحابة."
                        couldNotRead -> "مفيش نت ومفيش حاجة محفوظة على التليفون."
                        else -> "بيتم التحميل…"
                    },
                    look
                )
                if (failed != null || couldNotRead) {
                    Spacer(Modifier.height(6.dp))
                    ThemedButton("جرّب تاني", look, AccBtnKind.GHOST, onClick = { refresh++ })
                }
            }
        } else if (shown.isEmpty()) {
            InvoiceRow(look) {
                MutedText(
                    if (filter == Filter.ALL) "مفيش أرصدة مفتوحة. كل المرضى مسددين."
                    else "مفيش حد في الحالة دي",
                    look
                )
            }
        } else {
            shown.forEach { row ->
                Spacer(Modifier.height(8.dp))
                InvoiceRow(look) {
                    BalanceRow(
                        look = look,
                        money = money,
                        row = row,
                        onPay = { payingFor = row.patient.id },
                        onFile = { state.open(Route.PatientFile(row.patient.id)) },
                        onWhatsApp = {
                            val text = reminderText(row.patient.name, money.text(row.balance))
                            message = if (openClinicWhatsApp(context, row.patient.phone, text)) {
                                "فتحنا واتساب بيزنس العيادة على شات ${row.patient.name}"
                            } else {
                                "واتساب بيزنس مش متسطب — مفيش رسالة اتبعتت"
                            }
                        }
                    )
                }
            }
        }

        if (!ready) {
            Text(
                "بيتم التحميل…",
                fontSize = T.meta,
                color = look.p.muted,
                modifier = Modifier.padding(horizontal = look.side, vertical = 8.dp)
            )
        }
    }

    // ---- حوار حذف الدفعة (نفس المنطق بالحرف)
    val pendingDelete = deleteToday
    if (pendingDelete != null) {
        GlassAlertDialog(
            onDismissRequest = { deleteToday = null },
            // مسح دفعة فعل هدّام — الحوار بيتلوّن أحمر (`e46300b`).
            destructive = true,
            title = { Text("احذف الدفعة", fontSize = T.title, fontWeight = FontWeight.Bold, color = look.p.text) },
            text = { Text("الدفعة هتتشال من الحساب. متأكد؟", fontSize = T.body, color = look.p.text) },
            confirmButton = {
                ThemedButton("احذف", look, AccBtnKind.MINI_DANGER, onClick = {
                    val receipt = state.repo.deletePayment(pendingDelete)
                    deleteToday = null
                    state.bumpRevision()
                    refresh++
                    val stillThere = state.repo.patients().any { patient ->
                        state.repo.paymentsOf(patient.id).any { it.id == pendingDelete }
                    }
                    message = when {
                        stillThere -> "الدفعة ماتمسحتش — المستودع مارجعش تأكيد المسح"
                        receipt.state == WriteState.ACKED -> "الدفعة اتمسحت"
                        else -> "اتمسحت من الجهاز — والمسح مستني يتبعت"
                    }
                })
            },
            dismissButton = {
                ThemedButton("إلغاء", look, AccBtnKind.MINI_GHOST, onClick = { deleteToday = null })
            }
        )
    }

    // ---- حوار تسجيل الدفعة (شاشة موجودة، بتتفتح زي ما هي)
    val target = payingFor
    if (target != null) {
        PaymentDialog(
            state = state,
            presetPatientId = target.ifBlank { null },
            onDismiss = { payingFor = null },
            onSaved = { saved ->
                payingFor = null
                refresh++
                message = saved
            }
        )
    }
}

// =====================================================================================
// المكوّنات
// =====================================================================================

/** مقاسات الخط: أرقام المواصفة (§1) — متن 13.5، عنوان كارت 13.5/700، تسمية 10.5،
 *  تعليق/شيبس 10، رقم إحصائية 19/700 بتباعد -0.2، مبلغ كبير 21/700، صف 12.5. */
private object T {
    val body = 13.5.sp
    val title = 13.5.sp
    val rowTitle = 12.5.sp
    val label = 10.5.sp
    val meta = 10.sp
    val chip = 10.sp
    val statNumber = 19.sp
    val moneyBig = 21.sp
    val btn = 12.5.sp
    val btnMini = 11.sp
    val avatar = 14.sp
}

/**
 * كل اللي الثيم بيقوله للشاشة، محسوب مرة واحدة.
 *
 * مفيش لون مكتوب هنا: كل حاجة من `Palette`، والخلطات اللي في النموذج
 * (`color-mix`) بتتحسب بـ`lerp` و`copy(alpha)` بنفس النِسَب.
 */
private class Look(val skin: Skin, val p: Palette, val dark: Boolean) {
    val cardRadius: Dp = skin.shapes.card
    val chipRadius: Dp = skin.shapes.chip
    /**
     * نصف قطر الزرار من الثيم (`SkinShapes.button`).
     *
     * كان `chipRadius + 2.dp` لأن `SkinShapes` مكنش فيه حقل للزرار؛ الحقل اتضاف
     * (`85a0a54fe`)، والمواصفة بتفرّق بين الاتنين (`--r-btn` ≠ `--r-chip`):
     * الزجاجي زر 18 وشيبس 14، والهادي زر 10 وشيبس 8.
     */
    val buttonRadius: Dp = skin.shapes.button
    val borderW: Dp = skin.shapes.borderWidth
    /** «جريء» بيتعرّف من `cardStyle` مش من اسم الثيم — نفس قاعدة الرئيسية المتثيمة. */
    val hard: Boolean = skin.cardStyle == CardStyle.HARD
    /** ظل الكارت من الثيم (`Skin.cardShadow`). `null` = مفيش ظل. */
    val cardShadow: SkinShadow? = skin.cardShadow
    /** خط الإضاءة الثابت أعلى الكارت (`SkinGlass.cardTopLine`). `null` = مفيش خط. */
    val topLine: Color? = skin.glass.cardTopLine
    /** جسم الشاشة من الثيم: 12/14/20 ومسافة 12، و«هادي» 16/16/22 ومسافة 16. */
    val side: Dp = skin.shapes.bodySide

    private val hair: Color? =
        if (dark) (skin.shapes.hairlineDark ?: skin.shapes.hairline) else skin.shapes.hairline

    /** حد الشعرة: من الثيم، وإلا خط اللوحة (زي `ClinicCard`). */
    val hairline: Color = hair ?: p.line

    /** الحبر فوق الأكسنت — بيتحسب بالتباين مش بالتخمين (أبيض ولا غامق). */
    val onAccent: Color = bestInk(p.accent, p)

    /** زرار الثيم (`.btn`): تعبئة وحبر وحد وظل من `Skin.button`. */
    val button: SkinButton? = skin.button

    /** `.btn-ghost`: أكسنت 12٪ تعبئة و30٪ حد. */
    val ghostFill: Color = p.accent.copy(alpha = 0.12f)
    val ghostLine: Color = p.accent.copy(alpha = 0.30f)

    /**
     * سطح الكارت: الزجاجي بيبان زجاج بس لو السطح شفاف شوية (`cardFillAlpha`)،
     * والباقي مصمت — نفس قاعدة `ClinicCard` و«الفواتير».
     *
     * **بند مفتوح:** `.t-neon .card/.stat/.invoice` في النموذج = `surface 92% + accent`،
     * ومفيش توكن للسطح الممزوج (`Skin.cardFill`)، فالشاشة هنا زي الرئيسية على `p.surface`.
     */
    val surface: Color =
        if (skin.cardStyle == CardStyle.GLASS) p.surface.copy(alpha = if (dark) p.surface.alpha * skin.cardFillAlpha else 1f)
        else p.surface

    /**
     * شيبس الحالة من الثيم (`Skin.chips`) — البروتوتايب: `.t-gold[data-mode=dark]` شفاف
     * بحد ذهبي ٤٥٪. **مفيش فرع على اسم الثيم هنا خلاص**؛ اللي مالوش توكن بياخد حساب
     * البالِت زي الأول.
     */
    // مش `private`: `StatusChip` (دالة في نفس الملف) بتقرا `look.chips`، وعضو `private`
    // في كلاس مالوش وصول من برّه — حتى من نفس الملف.
    val chips = skin.chips

    /** `.chip-ok`: خلفية good 16٪، حد 35٪، ونص = 85٪ good + 15٪ حبر. */
    val okChipFill: Color = chips?.okFill ?: p.ok.copy(alpha = 0.16f)
    val okChipLine: Color = chips?.okLine ?: p.ok.copy(alpha = 0.35f)
    val okChipInk: Color = chips?.okInk ?: lerp(p.ok, p.text, 0.15f)

    /** `.chip-wait`: خلفية أكسنت 14٪، حد 32٪، ونص أكسنت. */
    val waitChipFill: Color = chips?.waitFill ?: p.accent.copy(alpha = 0.14f)
    val waitChipLine: Color = chips?.waitLine ?: p.accent.copy(alpha = 0.32f)

    /** `.chip-due`: خلفية bad 14٪، حد 32٪، ونص = 85٪ bad + 15٪ حبر. */
    val dueChipFill: Color = p.danger.copy(alpha = 0.14f)
    val dueChipLine: Color = p.danger.copy(alpha = 0.32f)
    val dueChipInk: Color = lerp(p.danger, p.text, 0.15f)

    /** دائرة الرقم/الأفاتار: أكسنت 18٪ فوق السطح، وحبرها بالتباين. */
    val circleFill: Color = lerp(p.surface, p.accent, 0.18f)
    val circleInk: Color = bestInk(circleFill, p)
}

private fun contrastRatio(a: Color, b: Color): Float {
    val la = a.luminance()
    val lb = b.luminance()
    return (maxOf(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
}

/** أعلى تباين من أحبار اللوحة على الخلفية دي — بدل ما نفترض أبيض أو أسود. */
private fun bestInk(bg: Color, p: Palette): Color {
    var best = p.onFill
    var bestRatio = contrastRatio(p.onFill, bg)
    listOf(p.text, p.bg, p.surface).forEach { candidate ->
        val ratio = contrastRatio(candidate, bg)
        if (ratio > bestRatio) {
            best = candidate
            bestRatio = ratio
        }
    }
    return best
}

private enum class AccBtnKind { PRIMARY, GHOST, MINI, MINI_GHOST, MINI_DANGER }

/**
 * الزرار: `.btn` (10/14، 12.5/700) و`.btn-mini` (6/10، 11/700).
 *
 * زر الأكسنت (`.btn`/`.btn-mini`) بياخد التعبئة والحبر والحد والظل من `Skin.button`
 * — نفس اللي «الفواتير» والرئيسية المتثيمة بيعملوه. `null` = تعبئة الأكسنت القديمة.
 * شكل ظل الزرار (تمويه/إزاحة) لسه مفيش له توكن؛ بيترسم `shadow(8.dp)` زي الرئيسية،
 * والهندسة بتاعة `--btn-shadow` في النموذج (٣px في «جريء» مثلًا) مستنية `ButtonShadow`.
 */
@Composable
private fun ThemedButton(
    text: String,
    look: Look,
    kind: AccBtnKind = AccBtnKind.PRIMARY,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val mini = kind == AccBtnKind.MINI || kind == AccBtnKind.MINI_GHOST || kind == AccBtnKind.MINI_DANGER
    val accent = kind == AccBtnKind.PRIMARY || kind == AccBtnKind.MINI
    val btn = look.button
    val shape = RoundedCornerShape(if (mini) look.chipRadius else look.buttonRadius)
    val (bg, ink, line) = when (kind) {
        AccBtnKind.PRIMARY, AccBtnKind.MINI ->
            Triple(
                btn?.bg ?: look.p.accent,
                btn?.ink ?: look.onAccent,
                btn?.border ?: if (look.hard) look.p.text else look.p.accent
            )
        // `.t-brutal .btn-ghost`: تعبئة فاتحة وحبر غامق وحد 2px — الحد التقيل نفسه
        // جاي من `shapes.borderWidth`، واللونين من اللوحة. (مفيش توكن لـ`.btn-ghost`.)
        AccBtnKind.GHOST, AccBtnKind.MINI_GHOST ->
            if (look.hard) Triple(look.p.text, look.p.bg, look.p.text)
            else Triple(look.ghostFill, look.p.accent, look.ghostLine)
        AccBtnKind.MINI_DANGER ->
            Triple(look.dueChipFill, look.dueChipInk, look.dueChipLine)
    }
    Box(
        modifier
            // ظل الزرار من الثيم قبل القص عشان يبان بره (زي الرئيسية و«الفواتير»).
            .then(
                Modifier.skinButtonShadow(if (accent) btn else null, shape)
            )
            .clip(shape)
            .background(bg)
            .border(look.borderW, line, shape)
            .skinClickable(onClick = onClick)
            .padding(
                horizontal = if (mini) 10.dp else 14.dp,
                vertical = if (mini) 6.dp else 10.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            fontSize = if (mini) T.btnMini else T.btn,
            fontWeight = FontWeight.Bold,
            color = ink,
            maxLines = 1,
            softWrap = false
        )
    }
}

/** الشيبس: 4/8، 10/700، نصف القطر `shapes.chip` (وحد «جريء» 2dp من الثيم). */
@Composable
private fun ThemedChip(text: String, look: Look, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(look.chipRadius)
    val bg = if (selected) look.p.accent else look.p.surface2
    val ink = if (selected) look.onAccent else look.p.muted
    val line = if (selected) look.p.accent else look.hairline
    Box(
        Modifier
            .clip(shape)
            .background(bg)
            .border(look.borderW, line, shape)
            .skinClickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text, fontSize = T.chip, fontWeight = FontWeight.Bold, color = ink, maxLines = 1, softWrap = false)
    }
}

/** كارت الإحصائية: حشو 11/12، عنوان 10.5، رقم 19/700 بتباعد -0.2، مسافة 2. */
@Composable
private fun StatTile(
    look: Look,
    label: String,
    value: String,
    unit: String?,
    hint: String,
    tint: Color,
    ink: Color,
    line: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(look.cardRadius)
    Column(
        modifier
            .cardShadowOf(look, shape)
            .clip(shape)
            .background(tint)
            .topLineOf(look)
            .border(look.borderW, line, shape)
            .padding(horizontal = 12.dp, vertical = 11.dp)
    ) {
        Text(label, fontSize = T.label, color = ink, maxLines = 2)
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                value,
                fontSize = T.statNumber,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2f).sp,
                color = ink,
                maxLines = 1
            )
            if (unit != null) Text(unit, fontSize = T.meta, color = ink)
        }
        if (hint.isNotBlank()) {
            Text(hint, fontSize = T.meta, color = ink, maxLines = 2)
        }
    }
}

/** صف فاتورة: `.invoice` — حشو 9/11، نصف قطر الكارت، نفس حد وظل الكارت. */
@Composable
private fun InvoiceRow(look: Look, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(look.cardRadius)
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = look.side)
            .cardShadowOf(look, shape)
            .clip(shape)
            .background(look.surface)
            .topLineOf(look)
            .border(look.borderW, look.hairline, shape)
            .padding(horizontal = 11.dp, vertical = 9.dp)
    ) {
        Column(content = content)
    }
}

/**
 * ظل الكارت/الصف من الثيم (`Skin.cardShadow`) — البروتوتايب بيدي `.invoice` و`.stat`
 * نفس `--card-shadow` بتاع `.card`. `null` = مفيش ظل (زي كروت الرئيسية)، و`HARD`
 * ظل صلب بإزاحة بدون تمويه.
 */
private fun Modifier.cardShadowOf(look: Look, shape: Shape): Modifier {
    val sh = look.cardShadow ?: return this
    if (look.hard) return drawBehind {
        val offX = sh.offsetX.dp.toPx()
        val offY = sh.offsetY.dp.toPx()
        drawRoundRect(
            color = sh.color,
            topLeft = Offset(offX, offY),
            size = Size(size.width, size.height),
            cornerRadius = CornerRadius(look.cardRadius.toPx(), look.cardRadius.toPx())
        )
    }
    return shadow(
        elevation = sh.blur.dp,
        shape = shape,
        clip = false,
        ambientColor = sh.color,
        spotColor = sh.color
    )
}

/**
 * خط الإضاءة الثابت فوق الكارت (`SkinGlass.cardTopLine`) — البروتوتايب بيرسمه
 * `inset 0 1px 0`: سطر واحد رفيع على الحرف العلوي، مش لمعة بتتحرك.
 */
private fun Modifier.topLineOf(look: Look): Modifier {
    val ink = look.topLine ?: return this
    return drawBehind {
        drawRect(color = ink, topLeft = Offset.Zero, size = Size(size.width, 1.dp.toPx()))
    }
}

/** فاصل شعرة بين صفوف الكارت (النموذج: `border-bottom: 1px solid var(--line)`). */
@Composable
private fun Hairline(look: Look) {
    Box(Modifier.fillMaxWidth().height(1.dp).background(look.hairline.copy(alpha = 0.55f)))
}

@Composable
private fun MutedText(text: String, look: Look) {
    Text(text, fontSize = T.body, color = look.p.muted)
}

/** مبلغ + وحدة «ج.م» أصغر جنبه (زي `MoneyText` الحالي، بأحجام الثيم). */
@Composable
private fun Amount(look: Look, text: String, size: TextUnit, color: Color) {
    val unit = " ج.م"
    val body = if (text.endsWith(unit)) text.dropLast(unit.length) else text
    Row(verticalAlignment = Alignment.Bottom) {
        Text(body, fontSize = size, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
        Text(unit, fontSize = T.meta, color = look.p.muted)
    }
}

/** صف دفعة في «مدفوعات النهاردة»: الاسم والمبلغ، وبعده الطريقة والملاحظات وحالة الكتابة. */
@Composable
private fun PaymentRow(
    state: AppState,
    look: Look,
    money: Money,
    patientName: String,
    pay: Payment,
    onDelete: () -> Unit,
    onRetry: () -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp).semantics(mergeDescendants = true) {}) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(patientName, fontSize = T.rowTitle, fontWeight = FontWeight.Bold, color = look.p.text)
            Amount(look, money.text(money.piasters(pay.amount)), T.rowTitle, look.p.text)
        }
        Text(
            "${pay.method.label} · سجّلها: ${pay.recordedBy.ifBlank { "—" }}" +
                (if (pay.note.isBlank()) "" else " · ${pay.note}") +
                // الملغاة سطر ظاهر ومعلّم، ومش داخل في «إجمالي النهاردة».
                (if (pay.isVoided) " · ملغاة" else ""),
            fontSize = T.meta,
            color = look.p.muted
        )
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PaymentWriteLine(state, pay.id, onRetry = onRetry)
            if (state.identity.can("delete")) {
                ThemedButton("احذف الدفعة", look, AccBtnKind.MINI_DANGER, onClick = onDelete)
            }
        }
    }
}

/** صف مديون في «تنبيه المتأخرين»: الاسم، اللي عليه، وزرّين (سداد / واتساب). */
@Composable
private fun OverdueRow(
    look: Look,
    money: Money,
    row: AccountRow,
    onPay: () -> Unit,
    onWhatsApp: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp).semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ThemedAvatar(row.patient.name, look)
        Column(Modifier.weight(1f)) {
            Text(row.patient.name, fontSize = T.rowTitle, fontWeight = FontWeight.Bold, color = look.p.text)
            Text(
                "عليه ${money.text(row.balance)} · ${Ar.overdueByDays(row.overdueDays.toInt())}",
                fontSize = T.meta,
                color = look.p.danger
            )
        }
        ThemedButton("سداد", look, AccBtnKind.MINI, onClick = onPay)
        ThemedButton("تذكير واتساب", look, AccBtnKind.MINI_GHOST, onClick = onWhatsApp)
    }
}

/** صف رصيد: أفاتار، الاسم، شارة الحالة، المبلغ، وتلات أزرار (دفعة / ملف / تذكير). */
@Composable
private fun BalanceRow(
    look: Look,
    money: Money,
    row: AccountRow,
    onPay: () -> Unit,
    onFile: () -> Unit,
    onWhatsApp: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        ThemedAvatar(row.patient.name, look)
        Column(Modifier.weight(1f)) {
            Text(row.patient.name, fontSize = T.rowTitle, fontWeight = FontWeight.Bold, color = look.p.text)
            Text(
                "آخر حركة " + (row.lastMovement?.let { Fmt.date(it) } ?: "—") +
                    if (row.openFollowUp) " · بيتابع — مش مديونية" else "",
                fontSize = T.meta,
                color = look.p.muted
            )
        }
        // شارة الحالة من شيبس النموذج: «متبقي» للمديون، «لهم رصيد» للدائن، «متابعة» للي بيتابع.
        // والرقم نفسه بيفضل ظاهر — الحمرا للدين الحقيقي بس (قراره ٢٩/١٢).
        when {
            row.balance > 0L && !row.openFollowUp -> StatusChip("متبقي", look, AccChipTone.DUE)
            row.balance > 0L -> StatusChip("متابعة", look, AccChipTone.WAIT)
            row.balance < 0L -> StatusChip("لهم رصيد", look, AccChipTone.OK)
        }
        Amount(
            look,
            money.owed(row.balance),
            T.rowTitle,
            when {
                row.balance > 0L && !row.openFollowUp -> look.p.danger
                row.balance < 0L -> look.p.primary
                else -> look.p.text
            }
        )
    }
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ThemedButton("دفعة", look, AccBtnKind.MINI_GHOST, onClick = onPay)
        ThemedButton("ملف", look, AccBtnKind.MINI_GHOST, onClick = onFile)
        // التذكير للمديون بس: اللي له رصيد أو مسدد مابنبعتلوش مطالبة بمبلغ.
        if (row.balance > 0L) {
            ThemedButton("تذكير واتساب", look, AccBtnKind.MINI, onClick = onWhatsApp)
        }
    }
}

private enum class AccChipTone { OK, WAIT, DUE }

@Composable
private fun StatusChip(text: String, look: Look, tone: AccChipTone) {
    val (fill, line, ink) = when (tone) {
        AccChipTone.OK -> Triple(look.okChipFill, look.okChipLine, look.okChipInk)
        AccChipTone.WAIT -> Triple(look.waitChipFill, look.waitChipLine, look.chips?.waitInk ?: look.p.accent)
        AccChipTone.DUE -> Triple(look.dueChipFill, look.dueChipLine, look.dueChipInk)
    }
    val shape = RoundedCornerShape(look.chipRadius)
    Box(
        Modifier
            .clip(shape)
            .background(fill)
            .border(look.borderW, line, shape)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text, fontSize = T.chip, fontWeight = FontWeight.Bold, color = ink, maxLines = 1, softWrap = false)
    }
}

/** أفاتار دايرة بحرف الاسم الأول — أكسنت 18٪ وحبر بالتباين (المقاس 36 من جدول §1). */
@Composable
private fun ThemedAvatar(name: String, look: Look) {
    Box(
        Modifier.size(36.dp).clip(CircleShape).background(look.circleFill),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name.trim().take(1),
            fontSize = T.avatar,
            fontWeight = FontWeight.Bold,
            color = look.circleInk,
            textAlign = TextAlign.Center
        )
    }
}

/** المبلغ من غير وحدة «ج.م»، عشان الوحدة تتعرض أصغر جنبه. */
private fun amountPart(money: Money, piasters: Long): String {
    val text = money.text(piasters)
    return if (text.endsWith(" ج.م")) text.dropLast(4) else text
}
