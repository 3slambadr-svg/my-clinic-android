package com.drbadr.myclinic.ui.prescriptions

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
                // اليمين: الجرعة العربي، آخرها عند نفس النقطة في كل سطر
                Text(
                    text = dose,
                    modifier = Modifier.weight(0.42f),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Right
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}
