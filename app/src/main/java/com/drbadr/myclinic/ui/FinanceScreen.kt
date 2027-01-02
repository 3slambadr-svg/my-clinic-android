package com.drbadr.myclinic.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.drbadr.myclinic.core.can

/**
 * **«المالية»** — تاب واحد في الشريط السفلي جواه تابين فرعيين (٢ يناير ٢٠٢٧).
 *
 * الفواتير والمدفوعات كانوا مكانين مختلفين (الفواتير تاب، والمدفوعات في «المزيد»)،
 * والاتنين نفس الصلاحية (`accounts`). دلوقتي هما قسمين في شاشة واحدة، والقسم اللي
 * مالوش صلاحية مابيظهرش — الحجب الحقيقي لسه على المسار (`permForRoute`) وعلى قواعد
 * فايرستور، مش على التاب.
 *
 * التاب المفتوح بيتحفظ في `rememberSaveable` عشان مايرجعش للفاتورة كل ما تتنقل.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(state: AppState) {
    val canInvoices = state.identity.can("accounts")
    val tabs = buildList {
        if (canInvoices) add("الفواتير")
        if (canInvoices) add("المدفوعات")
    }
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val idx = selected.coerceIn(0, (tabs.size - 1).coerceAtLeast(0))
    Column(Modifier.fillMaxSize()) {
        if (tabs.size > 1) {
            SecondaryTabRow(selectedTabIndex = idx) {
                tabs.forEachIndexed { i, label ->
                    Tab(selected = i == idx, onClick = { selected = i }, text = { Text(label) })
                }
            }
        }
        when (tabs.getOrNull(idx)) {
            "الفواتير" -> com.drbadr.myclinic.ui.themed.ThemedInvoicesScreen(state)
            "المدفوعات" -> PaymentsScreen(state)
            else -> Unit
        }
    }
}
