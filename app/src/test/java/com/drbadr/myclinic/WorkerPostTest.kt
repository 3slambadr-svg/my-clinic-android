package com.drbadr.myclinic

import com.drbadr.myclinic.core.WorkerPost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * جسم الطلب اللي بيروح للـWorker.
 *
 * الفحص ده بيمسك الحاجة اللي بتكسر التنبيه في صمت: JSON بايظ (اسم فيه `"` أو سطر
 * جديد) بيرجع 400 من الـWorker، والتنبيه بيضيع. والمفتاح نفسه مابيتحطش في الجسم —
 * مكانه الهيدر.
 */
class WorkerPostTest {

    @Test
    fun the_body_carries_the_text_and_the_document_mark() {
        val json = WorkerPost.json("حجز جديد\nمريم · 300 ج.م · سجّله منى", "bookings", "abc123")
        assertTrue("النص جوه الجسم: $json", json.contains("\"text\":\"حجز جديد\\nمريم · 300 ج.م · سجّله منى\""))
        assertTrue("المكان اللي الـWorker هيعلمه: $json", json.contains("\"mark\":{\"coll\":\"bookings\",\"id\":\"abc123\"}"))
        assertEquals("مفيش نص بره الحقول", '{', json.first())
        assertEquals("الجسم مقفول", '}', json.last())
    }

    @Test
    fun quotes_and_backslashes_are_escaped_so_the_worker_does_not_400() {
        val json = WorkerPost.json("د. \"محمود\" \\ عيادة", "patients", "p1")
        assertTrue("الاقتباس متعمول له escape: $json", json.contains("د. \\\"محمود\\\" \\\\ عيادة"))
        // مفيش اقتباس عريان جوه قيمة النص
        val body = json.substringAfter("\"text\":\"").substringBefore("\",\"mark\"")
        assertTrue("مفيش اقتباس غير مهرّب: $body", !body.replace("\\\"", "").contains('"'))
    }

    @Test
    fun a_mark_without_an_id_is_left_out_instead_of_sent_broken() {
        val json = WorkerPost.json("تنبيه", "bookings", "")
        assertTrue("مفيش mark فاضي: $json", !json.contains("\"mark\""))
    }

    @Test
    fun nothing_is_sent_before_the_app_attaches_a_context() {
        // من غير attach مفيش إرسال ومفيش استثناء — الاختبارات بتمشي في نفس المسار.
        WorkerPost.post("تنبيه", "bookings", "x")
        assertEquals("لسه مفيش نتيجة", "", WorkerPost.lastResult)
    }
}
