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

    // ---- عقد الـWorker الجديد (٢/١) ----

    @Test
    fun the_worker_message_carries_its_event_id_as_id() {
        // رسالة الـWorker: `data = {id, kind}` وبس، والنص في `notification`.
        val parsed = PushPayload.parse(
            mapOf("id" to "a1k2j3_1", "kind" to "payment"),
            noteTitle = "دفعة جديدة",
            noteBody = "فيه دفعة جديدة في العيادة"
        )
        assertEquals("a1k2j3_1", parsed.eventId)
        assertEquals("payment", parsed.kind)
        assertEquals("دفعة جديدة", parsed.title)
        assertEquals("فيه دفعة جديدة في العيادة", parsed.body)
        // مفيش `uid` في الرسالة: مش بنرميها عشان كده.
        val d = PushPayload.decide(parsed, "doctor-uid", canSeeMoney = true, seen = { false })
        assertTrue(d is PushDecision.Show)
    }

    @Test
    fun a_repeated_worker_message_is_dropped_by_its_id() {
        val parsed = PushPayload.parse(mapOf("id" to "a1k2j3_1", "kind" to "booking"))
        val d = PushPayload.decide(parsed, "doctor-uid", true, { it == "a1k2j3_1" })
        assertEquals(PushPayload.DROP_DUPLICATE, (d as PushDecision.Drop).reason)
    }

    @Test
    fun a_message_for_an_older_install_is_dropped_when_it_names_a_version() {
        val parsed = PushPayload.parse(mapOf("id" to "x", "kind" to "booking", "ver" to "2388"))
        val d = PushPayload.decide(
            parsed, "doctor-uid", true, { false }, installedVersionCode = 2389
        )
        assertEquals(PushPayload.DROP_NEWER_INSTALLED, (d as PushDecision.Drop).reason)
    }

    @Test
    fun a_message_without_a_version_is_always_shown() {
        // غياب رقم النسخة مش دليل على نسخة قديمة: بنعرض. (قرار ٢/١)
        val parsed = PushPayload.parse(mapOf("id" to "x", "kind" to "booking"))
        val d = PushPayload.decide(parsed, "doctor-uid", true, { false }, installedVersionCode = 9999)
        assertTrue(d is PushDecision.Show)
    }

    @Test
    fun a_message_for_this_exact_install_is_shown() {
        val parsed = PushPayload.parse(mapOf("id" to "x", "kind" to "booking", "ver" to "2389"))
        val d = PushPayload.decide(parsed, "doctor-uid", true, { false }, installedVersionCode = 2389)
        assertTrue(d is PushDecision.Show)
    }

    @Test
    fun an_arabic_digit_version_does_not_crash_the_parse() {
        // موبايل عربي: الرقم ممكن يوصل «٢٣٨٩». مش رقم لاتيني = صفر = «اعرض».
        val parsed = PushPayload.parse(mapOf("id" to "x", "kind" to "booking", "ver" to "٢٣٨٩"))
        assertEquals(2389, parsed.ver)
    }

    // ---- عقد الـWorker المحدّث: versionCode وurl ----

    @Test
    fun the_worker_version_code_is_read_as_a_number() {
        val parsed = PushPayload.parse(mapOf("id" to "x", "kind" to "update", "versionCode" to "2390"))
        assertEquals(2390, parsed.ver)
        val d = PushPayload.decide(parsed, "doctor-uid", true, { false }, installedVersionCode = 2391)
        assertEquals(PushPayload.DROP_NEWER_INSTALLED, (d as PushDecision.Drop).reason)
    }

    @Test
    fun a_version_code_outside_the_worker_bounds_is_no_version() {
        // نفس شرط الـWorker: ^\d{1,10}$ والرقم ≤ ٢٬٠٠٠٬٠٠٠٬٠٠٠.
        for (bad in listOf("", "abc", "12a", "12345678901", "2000000001", "-5", "1.5")) {
            assertEquals("قبول نسخة غير صالحة: $bad", 0, PushPayload.version(bad))
        }
        assertEquals(0, PushPayload.version("0"))
        assertEquals(2_000_000_000, PushPayload.version("2000000000"))
    }

    @Test
    fun only_an_https_link_survives() {
        assertEquals("https://clinic-bot.3slambadr.workers.dev/dl",
            PushPayload.link("https://clinic-bot.3slambadr.workers.dev/dl"))
        for (bad in listOf(
            "",
            "http://clinic-bot.3slambadr.workers.dev/dl",
            "javascript:alert(1)",
            "intent://x#Intent;scheme=evil;end",
            "https://",
            "https://nodot/x",
            "https://a.com/" + "x".repeat(600)
        )) {
            assertEquals("رابط كان المفروض يتشال: $bad", "", PushPayload.link(bad))
        }
    }

    @Test
    fun an_update_alert_carries_its_link_to_the_notification() {
        val parsed = PushPayload.parse(
            mapOf(
                "id" to "up1", "kind" to "update",
                "versionCode" to "2390", "url" to "https://clinic-bot.3slambadr.workers.dev/dl"
            )
        )
        assertEquals(PushPayload.KIND_UPDATE, parsed.kind)
        assertEquals("https://clinic-bot.3slambadr.workers.dev/dl", parsed.url)
    }
}
