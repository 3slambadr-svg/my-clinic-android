package com.drbadr.myclinic.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

/**
 * «فيه بيانات مش محفوظة» — حارس واحد لكل حوار فيه خانة كتابة.
 *
 * الحوارات كانت بتقفل من مفتاح الرجوع ومن «إلغاء» وترمي اللي اتكتب: مبلغ دفعة،
 * اسم مريض، ملاحظة على مصروف. اللي بيدوس غلط بيخسر شغل مريض واقف قدامه.
 *
 * القاعدة: بنقارن بالقيم اللي الحوار **فتح عليها**، مش بالفراغ — حوار تعديل
 * مفتوح ومش متلمس مش «بيانات مش محفوظة». والقيم دي بتتاخد من السجل نفسه
 * (`editing`/`existing`/`patient`)، مش من `remember`، عشان تفضل صح بعد دوران الشاشة.
 *
 * الاستخدام: [rememberDirtyGuard] بالقيم، [DirtyGuard.close] على `onDismissRequest`
 * وعلى «إلغاء»، و[UnsavedChangesDialog] **بعد** الحوار في الشجرة عشان تظهر فوقه.
 */
class DirtyGuard internal constructor(
    private val dirty: Boolean,
    private val askingState: MutableState<Boolean>
) {
    val asking: Boolean get() = askingState.value

    /** للرجوع و«إلغاء»: فاضي = يقفل على طول، فيه كتابة = يسأل الأول. */
    fun close(close: () -> Unit) {
        if (dirty) askingState.value = true else close()
    }

    fun keep() {
        askingState.value = false
    }

    fun discard(close: () -> Unit) {
        askingState.value = false
        close()
    }
}

/**
 * @param changes أزواج (القيمة اللي الحوار فتح عليها، القيمة دلوقتي).
 */
@Composable
fun rememberDirtyGuard(vararg changes: Pair<Any?, Any?>): DirtyGuard {
    val dirty = changes.any { (was, now) -> was != now }
    val asking = remember { mutableStateOf(false) }
    return DirtyGuard(dirty, asking)
}

@Composable
fun UnsavedChangesDialog(guard: DirtyGuard, onDiscard: () -> Unit) {
    if (!guard.asking) return
    AlertDialog(
        onDismissRequest = { guard.keep() },
        title = { Text("فيه بيانات مش محفوظة") },
        text = { Text("تقفل؟ اللي كتبته هيترمي.") },
        confirmButton = {
            TextButton(onClick = { guard.discard(onDiscard) }) { Text("قفل") }
        },
        dismissButton = {
            TextButton(onClick = { guard.keep() }) { Text("كمّل") }
        }
    )
}
