package com.drbadr.myclinic.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.drbadr.myclinic.ui.LocalPalette
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * سطر الدوا — SPEC 8.2، اللي الدكتور صحّحه مرتين:
 * الرقم + اسم الدوا الإنجليزي على الشمال، والجرعة العربي على اليمين، وخط رفيع تحتهم.
 *
 * الصف بيتفرض LTR صريح: في اتجاه RTL أول عنصر في Row بيقعد على اليمين، فلو سبناه
 * على حاله الاسم كان اتحرك للـ RTL والورقة اتقلبت عن ورقته.
 */
@Composable
fun RxDrugRow(number: Int, name: String, dose: String, modifier: Modifier = Modifier) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(modifier.fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalAlignment = Alignment.Top
            ) {
                // الشمال: الرقم واسم الدوا، LTR وثابتين
                Text(
                    text = "$number. $name",
                    modifier = Modifier.weight(0.58f),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Left
                )
                // مسافة صريحة بدل ما نعتمد على ترتيب العناصر
                Column(Modifier.width(12.dp)) {}
                // اليمين: الجرعة العربي، آخرها عند نفس النقطة في كل سطر.
                //
                // **الاتجاه هنا مش تفصيلة.** الصف كله متفرض LTR عشان الاسم الإنجليزي
                // يفضل على الشمال — والجرعة العربي جواه كانت بتاخد اتجاه الصف، يعني
                // قاعدة LTR. الجملة العربي اللي كلها عربي بتترسم زي ما هي في الحالتين،
                // لكن أول ما الجرعة تبدأ برقم — وده الشكل الغالب: «1 قرص كل 8 ساعات» —
                // الرقم بيتقذف على أقصى الشمال، يعني آخر السطر بدل أوله، والقارئ
                // بيقراها «ساعات 8 كل قرص 1». نفس الحكاية مع نقطة أو قوس في الآخر.
                // الاتجاه بقى صريح Rtl على الجرعة بس: الصف بيفضل زي الورقة، والسطر
                // بيتقري من اليمين زي الصفحة (`rx-canvas.js` بتحط direction='rtl').
                Text(
                    text = dose,
                    modifier = Modifier.weight(0.42f),
                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                    textAlign = TextAlign.Right
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

/**
 * صف الروشتة في القايمة — نسخة RxTab في التطبيق القديم بالحرف: أفاتار بحرف الاسم،
 * الاسم، وتحته «التاريخ · دواء واحد/N أدوية · أول دوا»، وجنبه «طباعة» وسلة (لصاحب
 * صلاحية الحذف بس)، والدوس على الصف بيفتح الروشتة.
 */
@Composable
fun RxListRow(
    name: String,
    date: String,
    count: Int,
    firstDrug: String,
    canDelete: Boolean,
    onOpen: () -> Unit,
    onPrint: () -> Unit,
    onDelete: () -> Unit
) {
    val pal = LocalPalette.current
    Card(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp)) {
        Row(
            // السطر كله بيتفتح بالدوس عليه، زي القديم بالظبط — مفيش زرار «فتح» ظاهر.
            // الوصف ده لقارئ الشاشة (ومسار الفحص بيدوّر على «فتح»): بيقول إن دوسة
            // السطر بتفتح الروشتة، من غير ما نزوّد زرار مش موجود في القديم.
            Modifier.fillMaxWidth().clickable { onOpen() }
                .semantics { contentDescription = "فتح" }
                .padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // الدايرة 40dp ثابتة، والحرف جواها بخط صغير بسطر واحد.
            //
            // القياس على 768px بخط 2.0: الحرف كان `bodyLarge` (14sp × 2 = 56px،
            // ارتفاع سطر 68px) في صندوق 34dp = 68px — يعني الحرف كان بيملا الدايرة
            // من فوق لتحت وبيبان طالع منها. الخط الصغير بيسيب فراغ حوالين الحرف
            // على 1.0 و2.0 بنفس الشكل.
            Box(
                Modifier.size(40.dp).background(pal.primaryWeak, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    name.trim().take(1),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = pal.primaryDark,
                    maxLines = 1,
                    softWrap = false
                )
            }
            // **الاسم وسطر التفاصيل بيلفّوا على 2.0 بدل ما يتقصّوا بنقط.**
            // المقيس على جهاز (رن 52036848767، api34-small، 768px، خط 2.0): عمود
            // النص 306px، وصندوق سطر التفاصيل 306x57، و«24/12/2026 · 2 أدوية ·
            // Augmentin 1g» طلع `ellipsized=true` — النص أطول من السطر الواحد اللي
            // السقف سامح بيه فاتقطع بنقط. الاسم نفس الحكاية مع أي اسم طويل.
            // السقف بيفضل سطر واحد تحت 1.5 (زي StoreMoneyBlock): على 1.0 الشكل
            // بالحرف زي ما هو، والفرق بيبدأ من 1.5.
            val wrapAll = androidx.compose.ui.platform.LocalDensity.current.fontScale >= 1.5f
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = if (wrapAll) Int.MAX_VALUE else 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = date + " · " + (if (count == 1) "دواء واحد" else "$count أدوية") +
                        if (firstDrug.isBlank()) "" else " · " + firstDrug,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = if (wrapAll) Int.MAX_VALUE else 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(onClick = onPrint) { Text("طباعة", maxLines = 1, softWrap = false) }
            if (canDelete) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "مسح الروشتة")
                }
            }
        }
    }
}
