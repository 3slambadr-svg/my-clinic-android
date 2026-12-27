package com.drbadr.myclinic

import com.drbadr.myclinic.ui.HEAD_ACTIONS
import com.drbadr.myclinic.ui.HeadAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * أزرار نهاية الهيدر: القمر والجرس والمحفظة **مع بعض** وبنفس الترتيب.
 *
 * الترتيب اتطلب مرتين، مرة نازل في الدرج (٢٥/١٢) ومرة طالع في البار (٢٧/١٢)،
 * والاختبار ده بيثبّت الصيغة اللي الهيدر بيرسمها فعلاً: [HEAD_ACTIONS] هي اللي
 * `ClinicHeader` بيلف عليها، مش قايمة تانية مكتوبة في مكان تاني.
 *
 * وزرار التحديث: اتشال بقراره ٢٥/١٢ («علامة الريفريش دي شيلها خالص»). لو حد رجّعه
 * كعضو في القايمة، أول تيست هنا بيحمر.
 */
class HeadBarOrderTest {

    @Test
    fun theThreeActionsAreTogetherInThisOrder() {
        assertEquals(
            listOf("الوضع الليلي", "الإشعارات", "الحسابات"),
            HEAD_ACTIONS.map { it.desc }
        )
    }

    @Test
    fun noRefreshButtonInTheHeader() {
        assertTrue(
            "زرار التحديث ممنوع يرجع للهيدر — أي عضو جديد لازم يكون قرار جديد من الدكتور",
            HEAD_ACTIONS.none { it.name.contains("REFRESH") || it.desc.contains("تحديث") }
        )
        assertEquals("تلات أزرار بس", 3, HEAD_ACTIONS.size)
    }

    @Test
    fun everyActionSaysWhatItDoes() {
        HeadAction.values().forEach {
            assertTrue("«${it.name}» من غير وصف — الأيقونة لوحدها مش بتقول حاجة لقارئ الشاشة", it.desc.isNotBlank())
        }
    }
}
