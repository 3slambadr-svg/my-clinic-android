package com.drbadr.myclinic

import com.drbadr.myclinic.core.PushPayload
import com.drbadr.myclinic.core.PushProbe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * عقد اختبار الإشعار (`/test-push`) — الجزء اللي بيتقاس من غير محاكي.
 *
 * اللي بيتقاس: معرّف الاختبار مطابق لشرط الـWorker (`^[A-Za-z0-9_-]{6,64}$`)، وشكل
 * الجسم، والرسالة اللي بترجع بتقرا `kind == "test"` و`probeId`.
 */
class PushProbeTest {

    private val workerPattern = Regex("^[A-Za-z0-9_-]{6,64}$")

    @Test
    fun the_probe_id_matches_the_worker_pattern() {
        for (now in listOf(0L, 1L, 1767225600000L, Long.MAX_VALUE)) {
            for (n in 0..3) {
                val id = PushProbe.newId(now, n)
                assertTrue("معرّف مرفوض من الـWorker: $id", workerPattern.matches(id))
                assertTrue("فحص التطبيق رفض معرّف الـWorker قبله: $id", PushProbe.validId(id))
            }
        }
    }

    @Test
    fun the_app_check_rejects_what_the_worker_rejects() {
        for (bad in listOf("", "abc", "abcde", "a".repeat(65), "abc def", "abc/def", "abc.def", "abc\\def")) {
            assertFalse("معرّف كان المفروض يترفض: $bad", PushProbe.validId(bad))
        }
        assertTrue(PushProbe.validId("pr000001_1"))
        assertTrue(PushProbe.validId("A-b_c9"))
    }

    @Test
    fun the_body_carries_only_the_probe_id() {
        assertEquals("{\"probeId\":\"pr000001_1\"}", PushProbe.body("pr000001_1"))
    }

    @Test
    fun the_test_message_is_read_as_a_test_with_its_probe() {
        val parsed = PushPayload.parse(
            mapOf("id" to "t1", "kind" to "test", "probeId" to "pr000001_1"),
            noteTitle = "إشعار تجريبي",
            noteBody = "لو شفت ده يبقى الإشعارات شغالة"
        )
        assertEquals("test", parsed.kind)
        assertEquals("pr000001_1", parsed.probeId)
        assertEquals("إشعار تجريبي", parsed.title)
    }

    @Test
    fun a_normal_message_has_no_probe() {
        val parsed = PushPayload.parse(mapOf("id" to "x", "kind" to "booking"))
        assertEquals("", parsed.probeId)
    }
}
