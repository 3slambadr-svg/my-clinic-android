package com.drbadr.myclinic

import com.drbadr.myclinic.core.Audit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * حدث «خطأ في التطبيق» في السحابة: نفس مستند السجل بالحرف، ونفس الحقول.
 *
 * سكريبت تلجرام بيقرا مجموعة `audit` ويبعت اللي فيها. الحدث الجديد ممنوع يكون له
 * شكل تاني — لا مجموعة جديدة ولا حقل زايد ولا ناقص — وإلا القارئ في السحابة هيشوفه
 * مختلف عن باقي التنبيهات.
 *
 * والخصوصية: اللي بيتكتب كود البوابة واسمها بالعربي وبس. نص الخطأ نفسه (اللي ممكن
 * يكون فيه اسم مريض أو رقم) مابيعدّيش — نفس قاعدة الإشعار (SPEC 12.3).
 */
class AppErrorEventTest {

    private fun deleteEvent() = Audit.fields(
        kind = Audit.KIND_DELETE,
        uid = "u1",
        by = "منى",
        session = "s1",
        seq = 1,
        at = 1_000L,
        targetId = "p1",
        targetName = "منى"
    )

    private fun errorEvent(by: String = "منى") = Audit.errorFields(
        uid = "u1",
        by = by,
        session = "s2",
        seq = 7,
        at = 2_000L,
        guard = "SYNC",
        label = "المزامنة"
    )

    @Test
    fun theErrorEventHasExactlyTheFieldsOfEveryOtherEvent() {
        assertEquals(deleteEvent().keys, errorEvent().keys)
    }

    @Test
    fun itIsItsOwnKindAndNamesTheGuard() {
        val e = errorEvent()
        assertEquals("app_error", e["kind"])
        assertEquals("SYNC", e["targetId"])
        assertEquals("المزامنة", e["targetName"])
        assertEquals("u1", e["byUid"])
        assertEquals("منى", e["by"])
        assertEquals(7, e["seq"])
        assertEquals(2_000L, e["at"])
    }

    @Test
    fun noCauseAndNoDetailRideAlong() {
        val e = errorEvent()
        assertFalse("مفيش حقل للسبب", e.containsKey("cause"))
        assertFalse("مفيش حقل للي حصل", e.containsKey("action"))
        assertEquals("", e["note"])
        assertEquals("", e["screen"])
        // اللي بيتكتب كله: نوع الحدث، الوقت، صاحبه، الجلسة، الترتيب، البوابة.
        assertEquals(10, e.size)
    }

    @Test
    fun anUnknownNameKeepsTheShapeAndStillReports() {
        val e = errorEvent(by = "")
        assertEquals(deleteEvent().keys, e.keys)
        assertEquals("", e["by"])
        assertTrue("الحدث بيتكتب من غير اسم بدل ما يتبلع", e["byUid"] == "u1")
    }
}
