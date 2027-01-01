package com.drbadr.myclinic.ui.settings

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.rememberKeptScroll
import com.drbadr.myclinic.ui.screenBottomInset

/**
 * شاشة رمز التحميل — اللي بتفتح من أيقونة الدرج تحت «خروج» (طلبه ٣٠/١٢).
 *
 * نفس الكارت اللي في آخر الإعدادات بالحرف ([QrCard])، مش نسخة تانية: لو الرمز أو
 * اللينك اتغيروا، الاتنين بيتغيّروا مع بعض.
 */
@Composable
fun QrDownloadPage(state: AppState) {
    val ctx: Context = LocalContext.current
    val say: (String) -> Unit = { msg -> Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show() }
    Column(
        Modifier.fillMaxSize()
            .verticalScroll(rememberKeptScroll("qrpage:1"))
            .screenBottomInset()
    ) {
        QrCard(ctx, say)
    }
}
