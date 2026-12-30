package com.drbadr.myclinic

import com.drbadr.myclinic.core.PushPayload
import com.drbadr.myclinic.core.PushDecision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * القرارات اللي بتحدد إشعار السيرفر بيوصل ولا لأ — من غير محاكي، لأن القرار في
 * [PushPayload] بره أي كود أندرويد.
 *
 * اللي بيتقاس هنا هو نفسه اللي بيحصل في [com.drbadr.myclinic.core.Notify]
 * والتطبيق مقفول: مين يستاهل، ومين يشوف إيه، والحدث المكرر.
 */
class PushPayloadTest {

    private fun push(
        kind: String = "booking",
        by: String = "منى",
        eventId: String = "bookings:b1:2026-12-29T10:00:00Z",
        uid: String = "doctor-uid",
        title: String = "",
        body: String = ""
    ) = PushPayload.parse(
        mapOf(
            PushPayload.KEY_KIND to kind,
            PushPayload.KEY_BY to by,
            PushPayload.KEY_EVENT_ID to eventId,
            PushPayload.KEY_UID to uid,
            PushPayload.KEY_TITLE to title,
            PushPayload.KEY_BODY to body
        )
    )

    @Test
    fun a_push_addressed_to_this_account_is_shown() {
        val d = PushPayload.decide(push(), "doctor-uid", canSeeMoney = true, seen = { false })
        assertTrue(d is PushDecision.Show)
        assertEquals("حجز جديد", (d as PushDecision.Show).title)
        assertEquals("سجّله: منى", d.body)
    }

    @Test
    fun a_push_addressed_to_another_account_is_dropped() {
        val d = PushPayload.decide(push(uid = "assistant-uid"), "doctor-uid", true, { false })
        assertEquals(PushPayload.DROP_OTHER_ACCOUNT, (d as PushDecision.Drop).reason)
    }

    @Test
    fun a_device_with_no_signed_in_account_takes_nothing() {
        val d = PushPayload.decide(push(), "", true, { false })
        assertEquals(PushPayload.DROP_NOT_SIGNED_IN, (d as PushDecision.Drop).reason)
    }

    @Test
    fun the_same_event_is_not_said_twice() {
        val seenKey = push().eventId
        val d = PushPayload.decide(push(), "doctor-uid", true, { it == seenKey })
        assertEquals(PushPayload.DROP_DUPLICATE, (d as PushDecision.Drop).reason)
    }

    @Test
    fun a_different_event_after_the_same_doc_is_still_shown() {
        // تعديل بعد الحجز = نفس المستند، `updatedAt` جديد، و`eventId` جديد.
        val d = PushPayload.decide(
            push(eventId = "bookings:b1:2026-12-29T11:00:00Z"),
            "doctor-uid", true,
            { it == "bookings:b1:2026-12-29T10:00:00Z" }
        )
        assertTrue(d is PushDecision.Show)
    }

    @Test
    fun the_payload_text_is_used_on_a_device_that_sees_money() {
        val d = PushPayload.decide(
            push(title = "دفعة جديدة — منى", body = "400 ج.م · كاش · سجّلها سارة"),
            "doctor-uid", canSeeMoney = true, seen = { false }
        )
        assertEquals("دفعة جديدة — منى", (d as PushDecision.Show).title)
        assertEquals("400 ج.م · كاش · سجّلها سارة", d.body)
    }

    @Test
    fun a_device_that_cannot_see_money_never_shows_the_payload_text() {
        // ده الفحص اللي بيمنع مبلغ في الـpayload من إنه يوصل لجهاز مساعد حتى لو
        // اللي بعت حطّه: النص بيتبني على الجهاز من النوع والاسم بس.
        val d = PushPayload.decide(
            // الجهاز ده بتاع المساعد: لازم الـuid في الرسالة يكون هو نفسه،
            // وإلا القرار بيرميها كـ«حساب تاني» قبل ما يوصل لفحص النص.
            push(kind = "payment", by = "سارة", uid = "assistant-uid",
                 title = "دفعة جديدة — منى", body = "1,250 ج.م · كاش"),
            "assistant-uid", canSeeMoney = false, seen = { false }
        )
        val shown = d as PushDecision.Show
        assertEquals("دفعة جديدة", shown.title)
        assertEquals("سجّلها: سارة", shown.body)
        assertFalse("المبلغ اتسرّب: " + shown.body, shown.body.contains("ج.م"))
        assertFalse("اسم المريض اتسرّب: " + shown.title, shown.title.contains("منى"))
    }

    @Test
    fun an_unknown_payload_key_contributes_nothing() {
        val parsed = PushPayload.parse(
            mapOf(
                "kind" to "booking",
                "by" to "منى",
                "patientName" to "منى عبد الله",
                "amount" to "400",
                "phone" to "01000000000"
            )
        )
        assertEquals("", parsed.title)
        assertEquals("", parsed.body)
        assertEquals("", parsed.uid)
        assertEquals("", parsed.eventId)
        val d = PushPayload.decide(parsed, "doctor-uid", canSeeMoney = true, seen = { false })
        val shown = d as PushDecision.Show
        assertFalse(shown.body.contains("0100"))
        assertFalse(shown.body.contains("400"))
    }

    @Test
    fun an_empty_push_never_shows_an_empty_notification() {
        val d = PushPayload.decide(
            PushPayload.parse(emptyMap()), "doctor-uid", canSeeMoney = true, seen = { false }
        )
        // حتى الرسالة الفاضية بتطلع نص مفهوم («تحديث في العيادة» + «سجّله: حد تاني»)
        // ومش بتطلع فراغ — ولو طلع فراغ بيتشال بسبب مكتوب.
        if (d is PushDecision.Show) {
            assertTrue(d.title.isNotBlank())
            assertTrue(d.body.isNotBlank())
        } else {
            assertEquals(PushPayload.DROP_EMPTY, (d as PushDecision.Drop).reason)
        }
    }
}
