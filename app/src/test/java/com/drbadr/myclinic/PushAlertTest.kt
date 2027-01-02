package com.drbadr.myclinic

import com.drbadr.myclinic.core.PushAlert
import com.drbadr.myclinic.core.PushNote
import com.drbadr.myclinic.core.PushText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * عقد النداء على سيرفر الإشعارات (`/alert`) — الجزء النقي اللي بيتقاس من غير محاكي.
 *
 * اللي بيتقاس: أي كتابة بتستاهل نداء، وشكل معرّف مستند الـoutbox (قاعدة الـWorker
 * بترفض أي معرّف مش `^[A-Za-z0-9_-]{1,80}$`)، وحقول المستند، وشكل الجسم، والحكم
 * على كود الرد، ونص التنبيه اللي بيسافر.
 */
class PushAlertTest {

    @Test
    fun the_important_writes_ask_for_an_alert() {
        for (reason in listOf(
            "booking-new", "booking-edit", "booking-status", "booking-delete",
            "payment-new", "payment-edit", "payment-delete",
            "discount-new", "discount-edit", "discount-delete",
            "patient-new", "patient-edit", "patient-delete",
            "audit-screen", "audit-app_error"
        )) {
            assertTrue("مش بيستاهل نداء: $reason", PushAlert.wants(reason))
        }
    }

    @Test
    fun the_automatic_and_internal_reasons_do_not() {
        // الترحيل التلقائي مش كتابة من حد، و`worker-fallback` سبب داخلي لـWorkerPost.
        for (reason in listOf("rollover-booking", "rollover-followup", "worker-fallback", "")) {
            assertFalse("مش المفروض ينادي: $reason", PushAlert.wants(reason))
        }
    }

    @Test
    fun the_outbox_document_id_matches_the_worker_pattern() {
        val pattern = Regex("^[A-Za-z0-9_-]{1,80}$")
        for (now in listOf(0L, 1L, 1767225600000L, Long.MAX_VALUE)) {
            for (n in 1..3) {
                val id = PushAlert.docId(now, n)
                assertTrue("معرّف مرفوض من الـWorker: $id", pattern.matches(id))
            }
        }
    }

    @Test
    fun the_document_carries_the_six_fields_the_worker_reads() {
        val note = PushNote("booking", "حجز جديد", "فيه حجز جديد في العيادة", false)
        val doc = PushAlert.doc("a1_1", note)
        assertEquals(
            setOf("id", "title", "body", "kind", "money", "notified"),
            doc.keys
        )
        assertEquals("a1_1", doc["id"])
        assertEquals("booking", doc["kind"])
        assertEquals(false, doc["notified"])
        assertEquals(false, doc["money"])
    }

    @Test
    fun the_body_is_only_the_document_id() {
        assertEquals("{\"id\":\"a1_1\"}", PushAlert.body("a1_1"))
        // معرّف فيه علامة تنصيص كان بيكسر الـJSON — والهروب بيمنعه.
        assertFalse(PushAlert.body("a\"b").contains("\"a\"b\""))
    }

    @Test
    fun any_2xx_is_success() {
        assertTrue(PushAlert.accepted(200))
        assertTrue(PushAlert.accepted(204))
        assertTrue(PushAlert.accepted(299))
        assertFalse(PushAlert.accepted(199))
        assertFalse(PushAlert.accepted(300))
        assertFalse(PushAlert.accepted(401))
        assertFalse(PushAlert.accepted(502))
        assertFalse(PushAlert.accepted(-1))
    }

    @Test
    fun money_alerts_are_marked_and_others_are_not() {
        assertTrue(PushText.forReason("payment-new")!!.money)
        assertTrue(PushText.forReason("discount-new")!!.money)
        assertFalse(PushText.forReason("booking-new")!!.money)
        assertFalse(PushText.forReason("patient-edit")!!.money)
        assertFalse(PushText.forReason("audit-screen")!!.money)
    }

    @Test
    fun the_alert_text_carries_no_patient_data() {
        // الرسالة بتعدي على جوجل وبتتعرض على شاشة القفل: نوع الحدث وبس.
        for (reason in listOf(
            "booking-new", "payment-new", "discount-new", "patient-edit", "audit-screen"
        )) {
            val note = PushText.forReason(reason)!!
            assertTrue(note.title.isNotBlank())
            assertTrue(note.body.isNotBlank())
            assertFalse("فيه أرقام في نص التنبيه: " + note.body, note.body.any { it.isDigit() })
            assertFalse("فيه علامة مبلغ: " + note.body, note.body.contains("ج.م"))
        }
    }

    @Test
    fun a_reason_with_no_notification_is_null() {
        assertNull(PushText.forReason("rollover-booking"))
        assertNull(PushText.forReason(""))
    }

    @Test
    fun the_worker_kinds_are_the_ones_the_app_renders() {
        // النوع اللي بيسافر بيرجع للتطبيق في `data.kind`، و`NotifyText` بتبني منه
        // النص لو مفيش نص جاي من الـnotification.
        assertEquals("booking", PushText.forReason("booking-new")!!.kind)
        assertEquals("payment", PushText.forReason("payment-edit")!!.kind)
    }
}
