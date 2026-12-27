package com.drbadr.myclinic

import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.ui.saveFailed
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * «حفظ» مايقولش «اتضاف» إلا لو المستودع قال إنه حفظ.
 *
 * حوار النقص الجديد وحوار الاستور كانوا بيعملوا النداء وبعدين `ok = true` ثابتة —
 * الإيصال بيتشال. في نسخة القراءة فقط، أو لما المستودع يرفض، الشاشة كانت بتقول
 * «اتضاف للنواقص» / «الاستور اتضاف» والصنف مش محفوظ. الحوارات التانية في نفس
 * الملف (نص الرسالة، ودفعة الاستور) بتقرا الإيصال — فالحوارين دول كانوا الشاذين.
 *
 * القاعدة في مكان واحد: [saveFailed]. الفحص بيمشي على كل حالة إيصال ممكنة.
 */
class SaveFailedTest {

    private fun receipt(state: WriteState) = WriteReceipt("supplies", "sup1", state)

    @Test
    fun `a refused write is a failure`() {
        assertTrue(
            "المستودع رفض الكتابة والحوار بيعدّها نجاح",
            saveFailed(receipt(WriteState.FAILED))
        )
    }

    @Test
    fun `a write that threw is a failure too`() {
        assertTrue("نسخة قراءة فقط بترمي استثناء — وده فشل", saveFailed(null))
    }

    @Test
    fun `a queued or acknowledged write is a success`() {
        assertFalse("كتابة في الطابور مش فشل", saveFailed(receipt(WriteState.QUEUED)))
        assertFalse("كتابة اتأكدت مش فشل", saveFailed(receipt(WriteState.ACKED)))
    }
}
