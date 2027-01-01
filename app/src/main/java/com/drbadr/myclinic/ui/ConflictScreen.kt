package com.drbadr.myclinic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.PaymentConflict
import com.drbadr.myclinic.core.canSeeMoney
import java.time.Instant

/**
 * شاشة قرار الدفعة المتعارضة: نفس الدفعة اتكتبت من جهازين بمبلغين مختلفين، والدكتور
 * هو اللي يقول الصح — التطبيق مايحلّش محلّه ولا يرمي دفعة بصمت.
 *
 * **شاشة عرض بس.** مابتكتبش في السحابة ومابتلمسش الطابور ومش موصولة بأي تنقّل:
 * اللي بيستخدمها هو اللي بيحمّل قراره، واللي بيحمّله هو اللي بيعمل الكتابة.
 *
 * الأرقام هنا **فلوس**، فالشاشة دي مابتعرضش لمساعد من غير صلاحية «الحسابات».
 * الكومبوزابل ده نضيف (مفيش فيه ولا `AppState` ولا سياق)، فهو مايعرفش مين اللي فاتح
 * التطبيق؛ اللي بيسأل عن الصلاحية قبل ما الشاشة تترسم هو [ConflictScreenGuarded]،
 * واللي بيركّبها في التطبيق بينادي من الباب ده مش من هنا على طول.
 *
 * «الأول» في الشاشة هو `amountA`/`byA`/`atA` و«التاني» هو `amountB`/`byB`/`atB` —
 * نفس ترتيب أسماء الـcallbacks، عشان زرار «احتفظ بالأول» مايبقاش سؤال تاني.
 */
@Composable
fun ConflictScreen(
    conflict: PaymentConflict,
    onBothAreRight: () -> Unit,
    onKeepFirst: () -> Unit,
    onKeepSecond: () -> Unit,
    onLater: () -> Unit
) {
    GlassDialog(
        onDismiss = onLater,
        title = {
            Text(
                "دفعة متعارضة",
                style = MaterialTheme.typography.titleMedium,
                // لون النص من لوحة التطبيق مش من `onSurface`: في الوضع الليلي كان
                // رمادي على رمادي والتباين واطي (جولة الجهاز ٢٩/١٢).
                color = LocalPalette.current.text
            )
        },
        body = {
            Text(
                conflict.patientName.ifBlank { "مريض من غير اسم" },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                // اللي بيتعرض حاجة الدكتور يفهمها، مش معرّف مستند. لو الحجز مش معانا
                // وقت التعارض بنقولها بالنص بدل ما نحط id خام قدامه.
                if (conflict.bookingLabel.isNotBlank()) "الحجز: " + conflict.bookingLabel
                else if (conflict.bookingId.isBlank()) "زيارة من غير حجز"
                else "زيارة على الحساب",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            // المبلغين جانب بعض بنفس العرض: القرار مقارنة، والمقارنة اللي محتاجة تمرير
            // بتبقى قرار على اللي مكتوب في النص مش على الرقمين.
            //
            // **وعلى الخط الكبير بقوا تحت بعض.** على ٢.٠ العمود الواحد بيبقى ~٩٨dp،
            // و«29/12/2026» لوحده محتاج ~١١٠dp — فالتاريخ كان بيتقصّ («29/12/…»،
            // رن 52442147875 على `api34-font2`، والتست `ConflictScreenDeviceTest`
            // رجّع أحمر عليه: «the date is complete, not cut and not broken»).
            // تصغير خط التاريخ مش حل: تاريخ من غير سنة مش تاريخ، و`Clip` بتخفي القصّ
            // بدل ما توريه. من 1.5 وفوق كل ناحية بتاخد عرض اللوح كامل، فالمبلغ
            // والاسم والتاريخ والوقت كلهم بحجمهم العادي. تحت 1.5 الشكل زي ما هو.
            val wideFont = androidx.compose.ui.platform.LocalDensity.current.fontScale >= 1.5f
            if (wideFont) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ConflictSide(
                        label = "الأول",
                        amount = conflict.amountA,
                        by = conflict.byA,
                        at = conflict.atA,
                        modifier = Modifier.fillMaxWidth()
                    )
                    ConflictSide(
                        label = "التاني",
                        amount = conflict.amountB,
                        by = conflict.byB,
                        at = conflict.atB,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ConflictSide(
                        label = "الأول",
                        amount = conflict.amountA,
                        by = conflict.byA,
                        at = conflict.atA,
                        modifier = Modifier.weight(1f)
                    )
                    ConflictSide(
                        label = "التاني",
                        amount = conflict.amountB,
                        by = conflict.byB,
                        at = conflict.atB,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "«الدفعتين صح» بيشيل التعارض وبيحسب الدفعتين. «احتفظ بواحدة» بيشيل الدفعة التانية، " +
                    "وبيسيب سطر في سجل المراجعة.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        // «بعدين» مش قرار: الحوار بيتقفل والسؤال بيفضل مستني. اللمسة برّه الحوار
        // (onDismiss) بتعمل نفس الحاجة.
        // **القرارات برة التمرير.** على خط ٢.٠ الأزرار التلاتة كانت بتقع تحت الطيّة:
        // اللي بيبان هو «بعدين» بس، والدكتور بيدوس «بعدين» وهو مش شايف إن فيه قرار.
        // الذيل ثابت، والجسم اللي فوقه هو اللي بيتزحلق.
        confirm = {
            Column(Modifier.fillMaxWidth()) {
                Button(
                    shape = dialogButtonShape(),
                    onClick = onBothAreRight,
                    modifier = Modifier.fillMaxWidth().testTag("conflict.both")
                ) { Text("الدفعتين صح") }
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        shape = dialogButtonShape(),
                        onClick = onKeepFirst,
                        modifier = Modifier.weight(1f).testTag("conflict.keepFirst")
                    ) { Text("احتفظ بالأول") }
                    OutlinedButton(
                        shape = dialogButtonShape(),
                        onClick = onKeepSecond,
                        modifier = Modifier.weight(1f).testTag("conflict.keepSecond")
                    ) { Text("احتفظ بالتاني") }
                }
                TextButton(onClick = onLater, modifier = Modifier.testTag("conflict.later")) {
                    Text("بعدين")
                }
            }
        }
    )
}

/**
 * الباب اللي الشاشة بتتركّب منه: بيسأل عن صلاحية الفلوس الأول، ومايرسمش مبلغ ولا اسم
 * لو المساعد مالوش «الحسابات» — ولا حتى عنوان الشاشة.
 *
 * الرفض هنا مش شاشة فاضية: بيقول للمساعد إن دي صلاحية الدكتور وفين يفعّلها، زي أي
 * بوابة صلاحية تانية في التطبيق.
 */
@Composable
fun ConflictScreenGuarded(
    state: AppState,
    conflict: PaymentConflict,
    onBothAreRight: () -> Unit,
    onKeepFirst: () -> Unit,
    onKeepSecond: () -> Unit,
    onLater: () -> Unit
) {
    if (state.identity.canSeeMoney()) {
        ConflictScreen(conflict, onBothAreRight, onKeepFirst, onKeepSecond, onLater)
        return
    }
    GlassAlertDialog(
        onDismissRequest = onLater,
        title = { Text("محتاج صلاحية الحسابات") },
        text = {
            Text(
                "الشاشة دي فيها مبلغين مسجلين على نفس الدفعة. الدكتور يقدر يفعّل " +
                    "الحسابات للمساعد من الإعدادات ← المستخدمين والصلاحيات."
            )
        },
        confirmButton = { TextButton(onClick = onLater) { Text("تمام") } }
    )
}

/**
 * ناحية واحدة من التعارض: المبلغ، واللي سجّله، ووقته.
 *
 * الوقت بيتكتب بـ[Fmt] زي باقي التطبيق (١٢ ساعة ص/م وتاريخ أرقام)، ومابيتكتبش هنا
 * بتنسيق تاني — التاريخ اللي بيتكتب في مكانين بيتكتب بشكلين.
 */
@Composable
private fun ConflictSide(
    label: String,
    amount: Long,
    by: String,
    at: Long,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // المبلغ سطرين مسموحين: مع خط الجهاز الكبير «1,250 ج.م» مابتخلصش في
            // نص الحوار، والمبلغ اللي بيتقصّ بيبقى رقم تاني مش رقم مقروء بصعوبة.
            Text(
                Money.textOf(amount),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                if (by.isBlank()) "من غير اسم" else by,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                // سطرين على الخط الكبير: «منى (مساعد)» كانت بتتقصّ لـ«منى (مس…»
                // واللي سجّل الدفعة جزء من القرار.
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            // **التاريخ والوقت سطرين، ومفيش كسر جوه الرقم.** على خط ٢.٠ التاريخ كان
            // بيتقطع «29/12/2» + «026»، والوقت اللي بيفرّق الدفعتين بيتوه. التاريخ
            // كامل على سطر (مفيش لف)، والوقت على سطر تحته.
            Text(
                if (at > 0L) Fmt.date(Instant.ofEpochMilli(at)) else "الوقت مش مسجل",
                // نفس مقاس باقي السطر، ومفيش تصغير: الكارت على الخط الكبير بقى بعرض
                // اللوح كامل (فوق)، فالتاريخ بيدخل بحجمه. ولو ضاق تاني، النقط بتبان
                // (`Ellipsis`) بدل `Clip` اللي بتكتب «29/12/20» وتخلّي القصّ مستخبي.
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            if (at > 0L) {
                Text(
                    Fmt.time(Instant.ofEpochMilli(at)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
