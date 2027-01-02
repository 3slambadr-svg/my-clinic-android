package com.drbadr.myclinic.ui.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.screenBottomInset
import com.drbadr.myclinic.ui.TS
import com.drbadr.myclinic.ui.WeightBold
import java.time.Instant
import com.drbadr.myclinic.ui.rememberKeptScroll

/**
 * شاشة «سجل الأخطاء» — التطبيق القديم (`SettingsPage.cardErrors` + `ErrLog`):
 *
 *   «سجل الأخطاء (n)» · «آخر ٢٠ حاجة فشلت أو اتقفلت على الجهاز ده — لو حصلت مشكلة،
 *   صوّر الشاشة دي.» · كل سطر: الوقت، اسم البوابة، السبب، واللي اتعمل · «مفيش أخطاء
 *   مسجلة — تمام.» لما يبقى فاضي.
 *
 * وقاعدة الخصوصية زي ما هي: **مفيش اسم مريض ولا مبلغ** في السجل — `Diagnostics.sanitize`
 * بتشيلهم قبل الكتابة، والتصدير بيشيلهم تاني قبل ما النص يتنسخ أو يتبعت.
 */
@Composable
fun DiagnosticsPage(state: AppState) {
    val ctx = LocalContext.current
    val p = LocalPalette.current
    var confirmClear by remember { mutableStateOf(false) }
    var confirmUnreadable by remember { mutableStateOf(false) }
    val entries = remember(state.revision) { state.diag.all() }
    // **مخرج من غير مسح التطبيق** (٢/١): التحذير «بيانات مش مقروءة» كان بيفضل للأبد
    // والطريق الوحيد لإزالته كان مسح بيانات التطبيق — وده اللي التحذير نفسه بيمنعه.
    val unreadable = remember(state.revision) { com.drbadr.myclinic.core.Outbox.unreadableSlots() }

    Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("diagnosticspage:1")).screenBottomInset()) {

        if (unreadable.isNotEmpty()) {
            SettingsCard {
                HeadRow("بيانات مش مقروءة (${unreadable.size})")
                CardHint("بنود محفوظة على التليفون من مفتاح مش بيفك. لسه ماطلعتش للسحابة.")
                RowDivider()
                GhostBtn("امسحها بعد ما شفتها") { confirmUnreadable = true }
            }
        }

        SettingsCard {
            HeadRow("سجل الأخطاء" + if (entries.isNotEmpty()) " (${entries.size})" else "")

            if (entries.isEmpty()) {
                CardHint("مفيش أخطاء مسجلة — تمام.")
            } else {
                entries.forEach { e ->
                    RowDivider()
                    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                Fmt.dateTime(Instant.ofEpochMilli(e.at)),
                                style = TextStyle(fontSize = TS.meta, color = p.muted)
                            )
                            Text(
                                Guards.label(e.guard),
                                style = TextStyle(fontSize = TS.meta, fontWeight = WeightBold, color = p.primaryDark)
                            )
                        }
                        Text(
                            e.cause,
                            style = TextStyle(fontSize = TS.body, color = p.text)
                        )
                        CardHint(e.action + " · " + e.account)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GhostBtn("انسخ", enabled = entries.isNotEmpty()) {
                    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(
                        ClipData.newPlainText(
                            "سجل الأخطاء",
                            state.diag.export(state.repo.patients().map { it.name })
                        )
                    )
                    Toast.makeText(ctx, "اتنسخ", Toast.LENGTH_SHORT).show()
                }
                GhostBtn("ابعت", enabled = entries.isNotEmpty()) {
                    val text = state.diag.export(state.repo.patients().map { it.name })
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "سجل أخطاء My clinic")
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    runCatching { ctx.startActivity(Intent.createChooser(send, "ابعت السجل")) }
                }
                GhostBtn("مسح السجل", enabled = entries.isNotEmpty()) { confirmClear = true }
            }
        }
    }

    if (confirmUnreadable) GlassAlertDialog(
        destructive = true,
        onDismissRequest = { confirmUnreadable = false },
        title = { Text("مسح البنود المش مقروءة") },
        text = { Text("هتتمسح ${unreadable.size} خانة محفوظة على الجهاز ده. مش هينفع ترجع. متأكد؟") },
        confirmButton = {
            TextButton(onClick = {
                confirmUnreadable = false
                com.drbadr.myclinic.core.Outbox.clearUnreadable()
                state.bumpRevision()
            }) { Text("امسح") }
        },
        dismissButton = { TextButton(onClick = { confirmUnreadable = false }) { Text("إلغاء") } }
    )

    if (confirmClear) GlassAlertDialog(
        destructive = true,
        onDismissRequest = { confirmClear = false },
        title = { Text("مسح السجل") },
        text = { Text("تمسح كل سطور السجل من الجهاز ده؟ مفيش حاجة على السحابة بتتأثر.") },
        confirmButton = {
            TextButton(onClick = {
                confirmClear = false
                state.diag.clear()
                state.bumpRevision()
            }) { Text("مسح") }
        },
        dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("إلغاء") } }
    )
}
